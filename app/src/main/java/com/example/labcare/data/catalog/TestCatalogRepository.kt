package com.example.labcare.data.catalog

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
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


}

class RoomTestCatalogRepository {
    companion object {
        val sampleTests = listOf(
            TestEntity(
                id = "test_cbc",
                name = "Complete Blood Count (CBC)",
                imageUrl = "",
                description = "Evaluates overall health and detects a wide range of disorders, including anemia, infection, and leukemia.",
                parameters = listOf("Hemoglobin", "Total RBC Count", "WBC Count", "Platelet Count", "PCV", "MCV", "MCH", "MCHC"),
                costInPaise = 35000,
                reportAvailableDuration = "Within 24 Hours"
            ),
            TestEntity(
                id = "test_thyroid",
                name = "Thyroid Profile Total (T3, T4, TSH)",
                imageUrl = "",
                description = "Measures hormone levels to check how well your thyroid gland is functioning.",
                parameters = listOf("Total T3", "Total T4", "Thyroid Stimulating Hormone (TSH)"),
                costInPaise = 55000,
                reportAvailableDuration = "Within 24 Hours"
            ),
            TestEntity(
                id = "test_hba1c",
                name = "HbA1c (Glycated Hemoglobin)",
                imageUrl = "",
                description = "Provides an average of your blood sugar levels over the past 3 months for diabetes management.",
                parameters = listOf("HbA1c", "Estimated Average Glucose (eAG)"),
                costInPaise = 40000,
                reportAvailableDuration = "Within 12 Hours"
            ),
            TestEntity(
                id = "test_lipid",
                name = "Lipid Profile (Cholesterol Test)",
                imageUrl = "",
                description = "Assesses risk of cardiovascular disease by measuring total cholesterol, HDL, LDL, and triglycerides.",
                parameters = listOf("Total Cholesterol", "Triglycerides", "HDL Cholesterol", "LDL Cholesterol", "VLDL Cholesterol", "TC/HDL Ratio"),
                costInPaise = 50000,
                reportAvailableDuration = "Within 24 Hours"
            ),
            TestEntity(
                id = "test_lft",
                name = "Liver Function Test (LFT)",
                imageUrl = "",
                description = "Evaluates liver health, detecting inflammation, infection, or damage via various enzymes and proteins.",
                parameters = listOf("Bilirubin Total", "SGPT (ALT)", "SGOT (AST)", "Alkaline Phosphatase", "Total Protein", "Albumin", "Globulin"),
                costInPaise = 65000,
                reportAvailableDuration = "Within 24 Hours"
            ),
            TestEntity(
                id = "test_kft",
                name = "Kidney Function Test (KFT)",
                imageUrl = "",
                description = "Assesses how well your kidneys are filtering waste products from your blood.",
                parameters = listOf("Serum Creatinine", "Blood Urea Nitrogen (BUN)", "Uric Acid", "Serum Calcium", "Sodium", "Potassium", "Chloride"),
                costInPaise = 60000,
                reportAvailableDuration = "Within 24 Hours"
            ),
            TestEntity(
                id = "test_vit_db12",
                name = "Vitamin D & B12 Combo",
                imageUrl = "",
                description = "Checks essential vitamin levels crucial for bone strength, energy, immunity, and nerve function.",
                parameters = listOf("25-OH Vitamin D", "Vitamin B12 (Cyanocobalamin)"),
                costInPaise = 120000,
                reportAvailableDuration = "Within 36 Hours"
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
                id = "pkg_full_body",
                name = "Comprehensive Full Body Health Checkup",
                description = "Essential 75+ parameter health screening covering vital organs, diabetes, thyroid, vitamins, and cardiac markers.",
                imageUrl = "",
                testNames = listOf("Complete Blood Count", "Lipid Profile", "Liver Function Test", "Kidney Function Test", "Thyroid Profile", "HbA1c", "Vitamin D", "Vitamin B12", "Iron Profile"),
                costInPaise = 249900,
                reportAvailableDuration = "24-48 Hours"
            ),
            PackageEntity(
                id = "pkg_urban_smart",
                name = "Urban Executive Health Package",
                description = "Designed for busy urban lifestyles, covering stress markers, cardiac risk, diabetic screening, and complete organ panels.",
                imageUrl = "",
                testNames = listOf("Lipid Profile", "Liver Function Test", "Kidney Function Test", "HbA1c", "Thyroid Profile", "CBC", "Urine Routine"),
                costInPaise = 149900,
                reportAvailableDuration = "24 Hours"
            ),
            PackageEntity(
                id = "pkg_diabetic_care",
                name = "Diabetic Care & Monitoring Package",
                description = "Specialized package for tracking blood sugar control, kidney function, and lipid profile for diabetic individuals.",
                imageUrl = "",
                testNames = listOf("HbA1c", "Fasting Blood Sugar", "Lipid Profile", "Kidney Function Test", "Urine Microalbumin"),
                costInPaise = 99900,
                reportAvailableDuration = "24 Hours"
            ),
            PackageEntity(
                id = "pkg_women_wellness",
                name = "Women Wellness & Hormone Panel",
                description = "Targeted health screening for women covering thyroid, iron deficiency, vitamins, and general hematology.",
                imageUrl = "",
                testNames = listOf("Complete Blood Count", "Thyroid Profile", "Vitamin D & B12", "Iron Profile (Ferritin)", "Calcium"),
                costInPaise = 179900,
                reportAvailableDuration = "24-36 Hours"
            )
        )
    }
}
