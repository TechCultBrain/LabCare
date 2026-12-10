package com.example.labcare.data.catalog

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

enum class CartItemType {
    TEST,
    PACKAGE
}

data class CartItem(
    val id: String,
    val type: CartItemType,
    val name: String,
    val description: String,
    val priceInPaise: Long
)

data class CheckoutReceipt(
    val orderId: String,
    val totalInPaise: Long,
    val status: String,
    val serverOrderId: String? = null,
    val serverMessage: String? = null
)

/**
 * Repository boundary for local cart persistence and checkout.
 * A remote implementation can later return the server order id and message in CheckoutReceipt.
 */
interface CartRepository {
    fun observeCartItems(): Flow<List<CartItem>>
    suspend fun addPackage(packageId: String)
    suspend fun removeItem(type: CartItemType, itemId: String)
    suspend fun checkout(items: List<CartItem>): CheckoutReceipt
}

class RoomCartRepository(
    private val database: LabCareDatabase,
    private val dao: TestCatalogDao
) : CartRepository {
    override fun observeCartItems(): Flow<List<CartItem>> =
        combine(dao.observeSelectedTests(), dao.observeSelectedPackages()) { tests, packages ->
            buildList {
                tests.forEach { test ->
                    add(
                        CartItem(
                            id = test.id,
                            type = CartItemType.TEST,
                            name = test.name,
                            description = test.parameters.joinToString(" • "),
                            priceInPaise = test.costInPaise
                        )
                    )
                }
                packages.forEach { healthPackage ->
                    add(
                        CartItem(
                            id = healthPackage.id,
                            type = CartItemType.PACKAGE,
                            name = healthPackage.name,
                            description = healthPackage.testNames.joinToString(" • "),
                            priceInPaise = healthPackage.costInPaise
                        )
                    )
                }
            }
        }

    override suspend fun addPackage(packageId: String) {
        dao.selectPackage(SelectedPackageEntity(packageId, System.currentTimeMillis()))
    }

    override suspend fun removeItem(type: CartItemType, itemId: String) {
        when (type) {
            CartItemType.TEST -> dao.removeSelectedTest(itemId)
            CartItemType.PACKAGE -> dao.removeSelectedPackage(itemId)
        }
    }

    override suspend fun checkout(items: List<CartItem>): CheckoutReceipt {
        require(items.isNotEmpty()) { "Add at least one item before checkout." }
        val orderId = UUID.randomUUID().toString()
        val total = items.sumOf(CartItem::priceInPaise)
        database.withTransaction {
            dao.saveCheckoutOrder(
                CheckoutOrderEntity(
                    orderId = orderId,
                    createdAtEpochMillis = System.currentTimeMillis(),
                    status = "PENDING_SYNC",
                    totalInPaise = total
                )
            )
            dao.saveCheckoutOrderItems(
                items.map { item ->
                    CheckoutOrderItemEntity(
                        orderId = orderId,
                        itemId = item.id,
                        itemType = item.type.name,
                        name = item.name,
                        description = item.description,
                        priceInPaise = item.priceInPaise
                    )
                }
            )
            dao.clearSelectedTests()
            dao.clearSelectedPackages()
        }
        return CheckoutReceipt(
            orderId = orderId,
            totalInPaise = total,
            status = "Saved on this device"
        )
    }
}
