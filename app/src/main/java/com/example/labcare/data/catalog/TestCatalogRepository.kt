package com.example.labcare.data.catalog

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await

sealed interface SyncResult {
    data object Success : SyncResult
    data class Failure(val errorMessage: String) : SyncResult
}

interface TestCatalogRepository {
    fun observeTests(): Flow<List<TestEntity>>
    fun observeTest(testId: String): Flow<TestEntity?>
    fun observeSelectedTests(): Flow<List<TestEntity>>
    suspend fun ensureSeedCatalog(): SyncResult
    suspend fun addToSelectedTests(testId: String)
    suspend fun removeFromSelectedTests(testId: String)
    suspend fun saveTest(test: TestEntity): SyncResult
    suspend fun deleteTest(testId: String): SyncResult
    fun observeCheckoutOrderItems(): Flow<List<CheckoutOrderItemEntity>>
    suspend fun updateOrderStatus(orderId: String, itemType: String, itemId: String, status: String): SyncResult
}

class TestCatalogRepositoryImpl(
    private val dao: TestCatalogDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TestCatalogRepository {

    override fun observeTests(): Flow<List<TestEntity>> = dao.observeTests()

    override fun observeTest(testId: String): Flow<TestEntity?> = dao.observeTest(testId)

    override fun observeSelectedTests(): Flow<List<TestEntity>> = dao.observeSelectedTests()

    override suspend fun ensureSeedCatalog(): SyncResult {
        try {
            val snapshot = firestore.collection("tests").get().await()
            if (!snapshot.isEmpty) {
                val remoteTests = snapshot.documents.map { doc ->
                    TestEntity(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        description = doc.getString("description") ?: "",
                        parameters = doc.get("parameters") as? List<String> ?: emptyList(),
                        costInPaise = doc.getLong("costInPaise") ?: 0L,
                        reportAvailableDuration = doc.getString("reportAvailableDuration") ?: "",
                        isAvailable = doc.getBoolean("isAvailable") ?: true
                    )
                }
                dao.saveTests(remoteTests)
                return SyncResult.Success
            }
        } catch (e: Exception) {
            return SyncResult.Failure("Cloud sync failed: ${e.localizedMessage}. Using offline cache.")
        }
        return SyncResult.Success
    }

    override suspend fun addToSelectedTests(testId: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: error("Sign in to add tests to your cart.")
        firestore.collection("users").document(uid).collection("cart")
            .document("TEST_$testId")
            .set(mapOf("type" to "TEST", "itemId" to testId, "addedAtEpochMillis" to System.currentTimeMillis()))
            .await()
    }

    override suspend fun removeFromSelectedTests(testId: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: error("Sign in to edit your cart.")
        firestore.collection("users").document(uid).collection("cart")
            .document("TEST_$testId").delete().await()
    }

    override suspend fun saveTest(test: TestEntity): SyncResult {
        dao.saveTests(listOf(test))
        return try {
            firestore.collection("tests").document(test.id).set(test).await()
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to sync test '${test.name}' to cloud: ${e.localizedMessage}")
        }
    }

    override suspend fun deleteTest(testId: String): SyncResult {
        dao.deleteTest(testId)
        return try {
            firestore.collection("tests").document(testId).delete().await()
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to delete test from cloud: ${e.localizedMessage}")
        }
    }

    override fun observeCheckoutOrderItems(): Flow<List<CheckoutOrderItemEntity>> = callbackFlow {
        val registration = firestore.collectionGroup("orders").addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener
            val items = snapshot.documents.flatMap { order ->
                (order.get("items") as? List<*>)?.mapNotNull { raw ->
                    val item = raw as? Map<*, *> ?: return@mapNotNull null
                    val itemId = item["itemId"] as? String ?: return@mapNotNull null
                    val itemType = item["itemType"] as? String ?: return@mapNotNull null
                    CheckoutOrderItemEntity(
                        orderId = order.id,
                        itemId = itemId,
                        itemType = itemType,
                        name = item["name"] as? String ?: "",
                        description = item["description"] as? String ?: "",
                        priceInPaise = (item["priceInPaise"] as? Number)?.toLong() ?: 0L,
                        status = item["status"] as? String ?: "BOOKED"
                    )
                }.orEmpty()
            }
            trySend(items)
        }
        awaitClose { registration.remove() }
    }

    override suspend fun updateOrderStatus(orderId: String, itemType: String, itemId: String, status: String): SyncResult = try {
        val order = firestore.collectionGroup("orders").get().await().documents
            .firstOrNull { it.id == orderId } ?: return SyncResult.Failure("Order not found in Firestore.")
        firestore.runTransaction { transaction ->
            val current = transaction.get(order.reference)
            val items = (current.get("items") as? List<*>)?.mapNotNull { it as? Map<*, *> }.orEmpty()
            var found = false
            val updated = items.map { item ->
                if (item["itemId"] == itemId && item["itemType"] == itemType) {
                    found = true
                    item.mapKeys { it.key.toString() } + ("status" to status)
                } else item.mapKeys { it.key.toString() }
            }
            if (!found) error("Order item not found.")
            transaction.update(order.reference, "items", updated)
        }.await()
        SyncResult.Success
    } catch (e: Exception) {
        SyncResult.Failure("Failed to update order status: ${e.localizedMessage}")
    }
}

class RoomTestCatalogRepository {
    companion object {
        val sampleTests = listOf(
            TestEntity(
                id = "lipid-profile",
                name = "Lipid Profile",
                imageUrl = "",
                description = "Measures cholesterol and triglyceride levels to assess heart health.",
                parameters = listOf("Total Cholesterol", "HDL Cholesterol", "LDL Cholesterol", "Triglycerides"),
                costInPaise = 49900,
                reportAvailableDuration = "4 to 5 hours"
            ),
            TestEntity(
                id = "complete-blood-count",
                name = "Complete Blood Count",
                imageUrl = "",
                description = "Evaluates red cells, white cells, and platelets in your blood.",
                parameters = listOf("Hemoglobin", "RBC Count", "WBC Count", "Platelet Count"),
                costInPaise = 35000,
                reportAvailableDuration = "6 to 8 hours"
            ),
            TestEntity(
                id = "thyroid-profile",
                name = "Thyroid Profile",
                imageUrl = "",
                description = "Checks thyroid hormone levels to support thyroid health assessment.",
                parameters = listOf("T3", "T4", "TSH"),
                costInPaise = 55000,
                reportAvailableDuration = "Within 24 hours"
            )
        )
    }
}

interface HomeContentRepository {
    fun observeAdvertisements(): Flow<List<AdvertisementEntity>>
    fun observePackages(): Flow<List<PackageEntity>>
    fun observePackage(packageId: String): Flow<PackageEntity?>
    suspend fun ensureSeedHomeContent(): SyncResult
    suspend fun savePackage(pkg: PackageEntity): SyncResult
    suspend fun deletePackage(packageId: String): SyncResult
    suspend fun saveAdvertisement(ad: AdvertisementEntity): SyncResult
    suspend fun deleteAdvertisement(adId: String): SyncResult
    suspend fun seedFirestoreCollections(): SyncResult
}

class HomeContentRepositoryImpl(
    private val dao: TestCatalogDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : HomeContentRepository {
    override fun observeAdvertisements(): Flow<List<AdvertisementEntity>> = dao.observeAdvertisements()
    override fun observePackages(): Flow<List<PackageEntity>> = dao.observePackages()
    override fun observePackage(packageId: String): Flow<PackageEntity?> = dao.observePackage(packageId)

    override suspend fun ensureSeedHomeContent(): SyncResult {
        try {
            val adsSnapshot = firestore.collection("advertisements").get().await()
            if (!adsSnapshot.isEmpty) {
                val remoteAds = adsSnapshot.documents.map { doc ->
                    AdvertisementEntity(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        message = doc.getString("message") ?: "",
                        actionLabel = doc.getString("actionLabel") ?: "",
                        actionTarget = doc.getString("actionTarget") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        sortOrder = (doc.getLong("sortOrder") ?: 0L).toInt()
                    )
                }
                for (ad in remoteAds) dao.saveAdvertisement(ad)
            }

            val pkgSnapshot = firestore.collection("packages").get().await()
            if (!pkgSnapshot.isEmpty) {
                val remotePackages = pkgSnapshot.documents.map { doc ->
                    PackageEntity(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        description = doc.getString("description") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        testNames = doc.get("testNames") as? List<String> ?: emptyList(),
                        costInPaise = doc.getLong("costInPaise") ?: 0L,
                        reportAvailableDuration = doc.getString("reportAvailableDuration") ?: "",
                        isAvailable = doc.getBoolean("isAvailable") ?: true
                    )
                }
                for (pkg in remotePackages) dao.savePackage(pkg)
                return SyncResult.Success
            }
        } catch (e: Exception) {
            return SyncResult.Failure("Cloud sync failed: ${e.localizedMessage}. Using offline cache.")
        }
        return SyncResult.Success
    }

    override suspend fun savePackage(pkg: PackageEntity): SyncResult {
        dao.savePackage(pkg)
        return try {
            firestore.collection("packages").document(pkg.id).set(pkg).await()
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to sync package to cloud: ${e.localizedMessage}")
        }
    }

    override suspend fun deletePackage(packageId: String): SyncResult {
        dao.deletePackage(packageId)
        return try {
            firestore.collection("packages").document(packageId).delete().await()
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to delete package from cloud: ${e.localizedMessage}")
        }
    }

    override suspend fun saveAdvertisement(ad: AdvertisementEntity): SyncResult {
        dao.saveAdvertisement(ad)
        return try {
            firestore.collection("advertisements").document(ad.id).set(ad).await()
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to sync advertisement to cloud: ${e.localizedMessage}")
        }
    }

    override suspend fun deleteAdvertisement(adId: String): SyncResult {
        dao.deleteAdvertisement(adId)
        return try {
            firestore.collection("advertisements").document(adId).delete().await()
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to delete advertisement from cloud: ${e.localizedMessage}")
        }
    }

    override suspend fun seedFirestoreCollections(): SyncResult {
        return try {
            val defaultTests = RoomTestCatalogRepository.sampleTests
            for (test in defaultTests) {
                firestore.collection("tests").document(test.id).set(test).await()
            }
            val defaultPackages = RoomHomeContentRepository.samplePackages
            for (pkg in defaultPackages) {
                firestore.collection("packages").document(pkg.id).set(pkg).await()
            }
            val defaultAds = RoomHomeContentRepository.sampleAdvertisements
            for (ad in defaultAds) {
                firestore.collection("advertisements").document(ad.id).set(ad).await()
            }
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Failure("Failed to seed Firestore collections: ${e.localizedMessage}")
        }
    }
}

class RoomHomeContentRepository {
    companion object {
        val sampleAdvertisements = listOf(
            AdvertisementEntity(
                id = "home-wellness",
                title = "Take charge of your health",
                message = "Book your tests from home with LabCare.",
                actionLabel = "Explore tests",
                actionTarget = "tests",
                imageUrl = "",
                sortOrder = 0
            ),
            AdvertisementEntity(
                id = "home-checkup",
                title = "A little care goes a long way",
                message = "Explore health packages for your routine checkup.",
                actionLabel = "View packages",
                actionTarget = "packages",
                imageUrl = "",
                sortOrder = 1
            )
        )
        val samplePackages = listOf(
            PackageEntity(
                id = "wellness-basic",
                name = "Basic Wellness",
                description = "A set of routine tests for a general health overview.",
                imageUrl = "",
                testNames = listOf("Complete Blood Count", "Lipid Profile"),
                costInPaise = 79900,
                reportAvailableDuration = "Within 24 hours"
            ),
            PackageEntity(
                id = "heart-care",
                name = "Heart Care",
                description = "A focused collection of tests for heart health markers.",
                imageUrl = "",
                testNames = listOf("Lipid Profile", "Blood Glucose"),
                costInPaise = 99900,
                reportAvailableDuration = "Within 24 hours"
            ),
            PackageEntity(
                id = "thyroid-care",
                name = "Thyroid Care",
                description = "Tests that help review common thyroid markers.",
                imageUrl = "",
                testNames = listOf("Thyroid Profile", "Complete Blood Count"),
                costInPaise = 89900,
                reportAvailableDuration = "Within 24 hours"
            )
        )
    }
}
