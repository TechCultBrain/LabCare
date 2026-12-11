package com.example.labcare.data.catalog

import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration.Companion.milliseconds

interface TestCatalogRepository {
    fun observeTests(): Flow<List<TestEntity>>
    fun observeTest(testId: String): Flow<TestEntity?>
    fun observeSelectedTests(): Flow<List<TestEntity>>
    suspend fun ensureSeedCatalog()
    suspend fun addToSelectedTests(testId: String)
    suspend fun removeFromSelectedTests(testId: String)
}

class RoomTestCatalogRepository(
    private val dao: TestCatalogDao
) : TestCatalogRepository {
    override fun observeTests(): Flow<List<TestEntity>> = dao.observeTests()

    override fun observeTest(testId: String): Flow<TestEntity?> = dao.observeTest(testId)

    override fun observeSelectedTests(): Flow<List<TestEntity>> = dao.observeSelectedTests()

    override suspend fun ensureSeedCatalog() {
        if (dao.testCount() == 0) dao.seedTests(sampleTests)
    }

    override suspend fun addToSelectedTests(testId: String) {
        dao.selectTest(SelectedTestEntity(testId, System.currentTimeMillis()))
    }

    override suspend fun removeFromSelectedTests(testId: String) {
        dao.removeSelectedTest(testId)
    }

    private companion object {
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

class FirebaseTestCatalogRepository(
    private val dao: TestCatalogDao
) : TestCatalogRepository {
    override fun observeTests(): Flow<List<TestEntity>> = dao.observeTests()

    override fun observeTest(testId: String): Flow<TestEntity?> = dao.observeTest(testId)

    override fun observeSelectedTests(): Flow<List<TestEntity>> = dao.observeSelectedTests()

    override suspend fun ensureSeedCatalog() {
        // Simulate reading from Firebase / Remote API with fake remote list and syncing with local database
        kotlinx.coroutines.delay(700L.milliseconds)
        val remoteTests = listOf(
            TestEntity(
                id = "lipid-profile",
                name = "Lipid Profile (Cloud)",
                imageUrl = "",
                description = "Measures cholesterol and triglyceride levels synced from Firebase Firestore.",
                parameters = listOf("Total Cholesterol", "HDL Cholesterol", "LDL Cholesterol", "Triglycerides"),
                costInPaise = 49900,
                reportAvailableDuration = "4 to 5 hours"
            ),
            TestEntity(
                id = "complete-blood-count",
                name = "Complete Blood Count (Cloud)",
                imageUrl = "",
                description = "Evaluates red cells, white cells, and platelets synced from Firebase Firestore.",
                parameters = listOf("Hemoglobin", "RBC Count", "WBC Count", "Platelet Count"),
                costInPaise = 35000,
                reportAvailableDuration = "6 to 8 hours"
            ),
            TestEntity(
                id = "thyroid-profile",
                name = "Thyroid Profile (Cloud)",
                imageUrl = "",
                description = "Checks thyroid hormone levels synced from Firebase Firestore.",
                parameters = listOf("T3", "T4", "TSH"),
                costInPaise = 55000,
                reportAvailableDuration = "Within 24 hours"
            ),
            TestEntity(
                id = "hba1c-test",
                name = "HbA1c (Diabetes Cloud)",
                imageUrl = "",
                description = "Measures average blood sugar levels over the past 3 months (Cloud synced).",
                parameters = listOf("Estimated Average Glucose", "HbA1c Percentage"),
                costInPaise = 45000,
                reportAvailableDuration = "Within 6 hours"
            )
        )
        dao.saveTests(remoteTests)
    }

    override suspend fun addToSelectedTests(testId: String) {
        dao.selectTest(SelectedTestEntity(testId, System.currentTimeMillis()))
    }

    override suspend fun removeFromSelectedTests(testId: String) {
        dao.removeSelectedTest(testId)
    }
}

interface HomeContentRepository {
    fun observeAdvertisements(): Flow<List<AdvertisementEntity>>
    fun observePackages(): Flow<List<PackageEntity>>
    fun observePackage(packageId: String): Flow<PackageEntity?>
    suspend fun ensureSeedHomeContent()
}

class RoomHomeContentRepository(
    private val dao: TestCatalogDao
) : HomeContentRepository {
    override fun observeAdvertisements(): Flow<List<AdvertisementEntity>> = dao.observeAdvertisements()
    override fun observePackages(): Flow<List<PackageEntity>> = dao.observePackages()
    override fun observePackage(packageId: String): Flow<PackageEntity?> = dao.observePackage(packageId)

    override suspend fun ensureSeedHomeContent() {
        if (dao.advertisementCount() == 0) dao.seedAdvertisements(sampleAdvertisements)
        if (dao.packageCount() == 0) dao.seedPackages(samplePackages)
    }

    private companion object {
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

class FirebaseHomeContentRepository(
    private val dao: TestCatalogDao
) : HomeContentRepository {
    override fun observeAdvertisements(): Flow<List<AdvertisementEntity>> = dao.observeAdvertisements()
    override fun observePackages(): Flow<List<PackageEntity>> = dao.observePackages()
    override fun observePackage(packageId: String): Flow<PackageEntity?> = dao.observePackage(packageId)

    override suspend fun ensureSeedHomeContent() {
        // Simulate fetching from remote Firebase Firestore / REST API with fake list
        kotlinx.coroutines.delay(600L)
        dao.seedAdvertisements(remoteAdvertisements)
        dao.seedPackages(remotePackages)
    }

    private companion object {
        val remoteAdvertisements = listOf(
            AdvertisementEntity(
                id = "firebase-wellness",
                title = "Cloud Care with Firebase",
                message = "Live announcements synced from remote cloud database.",
                actionLabel = "Explore tests",
                actionTarget = "tests",
                imageUrl = "",
                sortOrder = 0
            ),
            AdvertisementEntity(
                id = "firebase-checkup",
                title = "Comprehensive Wellness",
                message = "Exclusive health packages fetched via remote API call.",
                actionLabel = "View packages",
                actionTarget = "packages",
                imageUrl = "",
                sortOrder = 1
            )
        )
        val remotePackages = listOf(
            PackageEntity(
                id = "firebase-full-body",
                name = "Advanced Full Body (Firebase)",
                description = "Fetched remotely from Firebase / API backend with fake sample list.",
                imageUrl = "",
                testNames = listOf("CBC", "Lipid Profile", "Thyroid Profile", "Liver Function"),
                costInPaise = 129900,
                reportAvailableDuration = "Within 12 hours"
            ),
            PackageEntity(
                id = "firebase-diabetes-care",
                name = "Diabetes Care (Firebase)",
                description = "Remote server synchronized health checkup package.",
                imageUrl = "",
                testNames = listOf("HbA1c", "Blood Glucose"),
                costInPaise = 59900,
                reportAvailableDuration = "Within 24 hours"
            )
        )
    }
}
