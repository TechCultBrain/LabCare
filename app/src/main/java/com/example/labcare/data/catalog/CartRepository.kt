package com.example.labcare.data.catalog

import androidx.room.withTransaction
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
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
    private val dao: TestCatalogDao,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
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
        val uid = auth.currentUser?.uid ?: error("Sign in to add packages to your cart.")
        firestore.collection("users").document(uid).collection("cart")
            .document("PACKAGE_$packageId")
            .set(mapOf("type" to "PACKAGE", "itemId" to packageId, "addedAtEpochMillis" to System.currentTimeMillis()))
            .await()
    }

    override suspend fun removeItem(type: CartItemType, itemId: String) {
        val uid = auth.currentUser?.uid ?: error("Sign in to edit your cart.")
        firestore.collection("users").document(uid).collection("cart")
            .document("${type.name}_$itemId").delete().await()
    }

    override suspend fun checkout(items: List<CartItem>): CheckoutReceipt {
        require(items.isNotEmpty()) { "Add at least one item before checkout." }
        val uid = auth.currentUser?.uid ?: error("Sign in to place an order.")
        val orderId = UUID.randomUUID().toString()
        val total = items.sumOf(CartItem::priceInPaise)
        val userRef = firestore.collection("users").document(uid)
        val orderItems = items.map { item ->
            mapOf(
                "itemId" to item.id,
                "itemType" to item.type.name,
                "name" to item.name,
                "description" to item.description,
                "priceInPaise" to item.priceInPaise,
                "status" to "BOOKED"
            )
        }
        val batch = firestore.batch()
        batch.set(userRef.collection("orders").document(orderId),
            mapOf(
                "createdAtEpochMillis" to System.currentTimeMillis(),
                "status" to "BOOKED",
                "totalInPaise" to total,
                "items" to orderItems
            )
        )
        for (item in items) {
            batch.delete(userRef.collection("cart").document("${item.type.name}_${item.id}"))
        }
        batch.commit().await()
        database.withTransaction {
            dao.saveCheckoutOrder(
                CheckoutOrderEntity(
                    orderId = orderId,
                    createdAtEpochMillis = System.currentTimeMillis(),
                    status = "BOOKED",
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
            status = "Booked"
        )
    }
}
