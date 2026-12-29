package com.example.labcare.data.catalog

import androidx.room.Dao
import androidx.room.Database
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lab_tests")
data class TestEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val parameters: List<String>,
    val costInPaise: Long,
    val reportAvailableDuration: String,
    @ColumnInfo(defaultValue = "1") val isAvailable: Boolean = true
)

@Entity(tableName = "selected_tests")
data class SelectedTestEntity(
    @PrimaryKey val testId: String,
    val addedAtEpochMillis: Long
)

@Entity(tableName = "selected_packages")
data class SelectedPackageEntity(
    @PrimaryKey val packageId: String,
    val addedAtEpochMillis: Long
)

@Entity(tableName = "checkout_orders")
data class CheckoutOrderEntity(
    @PrimaryKey val orderId: String,
    val createdAtEpochMillis: Long,
    val status: String,
    val totalInPaise: Long,
    val serverOrderId: String? = null,
    val serverMessage: String? = null
)

@Entity(tableName = "checkout_order_items", primaryKeys = ["orderId", "itemType", "itemId"])
data class CheckoutOrderItemEntity(
    val orderId: String,
    val itemId: String,
    val itemType: String,
    val name: String,
    val description: String,
    val priceInPaise: Long,
    @ColumnInfo(defaultValue = "'BOOKED'") val status: String = "BOOKED",
    val sampleCollectedAtEpochMillis: Long? = null,
    val reportReadyAtEpochMillis: Long? = null,
    val expectedReportAtEpochMillis: Long? = null,
    val reportUri: String? = null
) {
    @androidx.room.Ignore
    var orderCreatedAtEpochMillis: Long = 0L
}

@Entity(tableName = "lab_packages")
data class PackageEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val testNames: List<String>,
    val costInPaise: Long,
    val reportAvailableDuration: String,
    @ColumnInfo(defaultValue = "1") val isAvailable: Boolean = true
)

@Entity(tableName = "home_advertisements")
data class AdvertisementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val actionLabel: String,
    val actionTarget: String,
    val imageUrl: String,
    val sortOrder: Int
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_profile",
    val name: String = "",
    val age: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val height: String = "",
    val weight: String = "",
    val lastActivity: String = "",
    @ColumnInfo(defaultValue = "''") val profileImageUrl: String = "",
    val phone: String = "",
    val streetAddress: String = "",
    val city: String = "",
    val region: String = "",
    val postalCode: String = "",
    val bookingUpdatesEnabled: Boolean = true,
    val healthRemindersEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "''") val locationNote: String = "",
    @ColumnInfo(defaultValue = "0") val darkModeEnabled: Boolean = false,
    @ColumnInfo(defaultValue = "0") val isAdmin: Boolean = false
)

class CatalogConverters {
    @TypeConverter
    fun parametersToString(value: List<String>): String = value.joinToString("\u001F")

    @TypeConverter
    fun stringToParameters(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("\u001F")
}

@Dao
interface TestCatalogDao {
    @Query("SELECT * FROM user_profile WHERE id = 'local_profile' LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    @Query("SELECT * FROM lab_tests ORDER BY name COLLATE NOCASE")
    fun observeTests(): Flow<List<TestEntity>>

    @Query("SELECT * FROM lab_tests WHERE id = :testId LIMIT 1")
    fun observeTest(testId: String): Flow<TestEntity?>

    @Query("SELECT * FROM lab_tests WHERE id IN (SELECT testId FROM selected_tests) ORDER BY name COLLATE NOCASE")
    fun observeSelectedTests(): Flow<List<TestEntity>>

    @Query("SELECT COUNT(*) FROM lab_tests")
    suspend fun testCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTests(tests: List<TestEntity>)

    @Query("DELETE FROM lab_tests WHERE id = :testId")
    suspend fun deleteTest(testId: String)

    @Query("DELETE FROM lab_tests")
    suspend fun clearTests()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedTests(tests: List<TestEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun selectTest(selection: SelectedTestEntity)

    @Query("DELETE FROM selected_tests WHERE testId = :testId")
    suspend fun removeSelectedTest(testId: String)

    @Query("DELETE FROM selected_tests")
    suspend fun clearSelectedTests()

    @Query("SELECT * FROM lab_packages WHERE id IN (SELECT packageId FROM selected_packages) ORDER BY name COLLATE NOCASE")
    fun observeSelectedPackages(): Flow<List<PackageEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun selectPackage(selection: SelectedPackageEntity)

    @Query("DELETE FROM selected_packages WHERE packageId = :packageId")
    suspend fun removeSelectedPackage(packageId: String)

    @Query("DELETE FROM selected_packages")
    suspend fun clearSelectedPackages()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCheckoutOrder(order: CheckoutOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCheckoutOrderItems(items: List<CheckoutOrderItemEntity>)

    @Query("DELETE FROM checkout_orders")
    suspend fun clearCheckoutOrders()

    @Query("DELETE FROM checkout_order_items")
    suspend fun clearCheckoutOrderItems()

    @Query("SELECT * FROM checkout_orders ORDER BY createdAtEpochMillis DESC")
    fun observeCheckoutOrders(): Flow<List<CheckoutOrderEntity>>

    @Query("SELECT * FROM checkout_order_items ORDER BY orderId, name")
    fun observeCheckoutOrderItems(): Flow<List<CheckoutOrderItemEntity>>

    @Query("UPDATE checkout_order_items SET status = :status WHERE orderId = :orderId AND itemId = :itemId")
    suspend fun updateOrderStatus(orderId: String, itemId: String, status: String)

    @Query("SELECT * FROM lab_packages ORDER BY name COLLATE NOCASE")
    fun observePackages(): Flow<List<PackageEntity>>

    @Query("SELECT * FROM lab_packages WHERE id = :packageId LIMIT 1")
    fun observePackage(packageId: String): Flow<PackageEntity?>

    @Query("SELECT COUNT(*) FROM lab_packages")
    suspend fun packageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePackage(pkg: PackageEntity)

    @Query("DELETE FROM lab_packages WHERE id = :packageId")
    suspend fun deletePackage(packageId: String)

    @Query("DELETE FROM lab_packages")
    suspend fun clearPackages()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedPackages(packages: List<PackageEntity>)

    @Query("SELECT * FROM home_advertisements ORDER BY sortOrder")
    fun observeAdvertisements(): Flow<List<AdvertisementEntity>>

    @Query("SELECT COUNT(*) FROM home_advertisements")
    suspend fun advertisementCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAdvertisement(ad: AdvertisementEntity)

    @Query("DELETE FROM home_advertisements WHERE id = :adId")
    suspend fun deleteAdvertisement(adId: String)

    @Query("DELETE FROM home_advertisements")
    suspend fun clearAdvertisements()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedAdvertisements(advertisements: List<AdvertisementEntity>)
}

@Database(
    entities = [TestEntity::class, SelectedTestEntity::class, SelectedPackageEntity::class, PackageEntity::class, AdvertisementEntity::class, UserProfileEntity::class, CheckoutOrderEntity::class, CheckoutOrderItemEntity::class, HealthReading::class, NotificationEntity::class],
    version = 13,
    exportSchema = false
)
@TypeConverters(CatalogConverters::class)
abstract class LabCareDatabase : RoomDatabase() {
    abstract fun testCatalogDao(): TestCatalogDao
    abstract fun healthReadingDao(): HealthReadingDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN profileImageUrl TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM selected_tests")
                db.execSQL("DELETE FROM selected_packages")
                db.execSQL("DELETE FROM lab_tests")
                db.execSQL("DELETE FROM lab_packages")
                db.execSQL("DELETE FROM home_advertisements")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE lab_tests ADD COLUMN isAvailable INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE lab_packages ADD COLUMN isAvailable INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN isAdmin INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS notifications (id TEXT NOT NULL, title TEXT NOT NULL, message TEXT NOT NULL, timestampEpochMillis INTEGER NOT NULL, isRead INTEGER NOT NULL, type TEXT NOT NULL, PRIMARY KEY(id))")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS health_readings (id TEXT NOT NULL, type TEXT NOT NULL, value REAL NOT NULL, secondaryValue REAL, recordedAtEpochMillis INTEGER NOT NULL, syncedAtEpochMillis INTEGER, PRIMARY KEY(id))")
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS lab_packages (id TEXT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL, imageUrl TEXT NOT NULL, testNames TEXT NOT NULL, costInPaise INTEGER NOT NULL, reportAvailableDuration TEXT NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS home_advertisements (id TEXT NOT NULL, title TEXT NOT NULL, message TEXT NOT NULL, actionLabel TEXT NOT NULL, actionTarget TEXT NOT NULL, imageUrl TEXT NOT NULL, sortOrder INTEGER NOT NULL, PRIMARY KEY(id))")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS user_profile (id TEXT NOT NULL, name TEXT NOT NULL, age TEXT NOT NULL, gender TEXT NOT NULL, bloodGroup TEXT NOT NULL, height TEXT NOT NULL, weight TEXT NOT NULL, lastActivity TEXT NOT NULL, phone TEXT NOT NULL, streetAddress TEXT NOT NULL, city TEXT NOT NULL, region TEXT NOT NULL, postalCode TEXT NOT NULL, bookingUpdatesEnabled INTEGER NOT NULL, healthRemindersEnabled INTEGER NOT NULL, PRIMARY KEY(id))")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN locationNote TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN darkModeEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE checkout_order_items ADD COLUMN status TEXT NOT NULL DEFAULT 'BOOKED'")
                db.execSQL("ALTER TABLE checkout_order_items ADD COLUMN sampleCollectedAtEpochMillis INTEGER")
                db.execSQL("ALTER TABLE checkout_order_items ADD COLUMN reportReadyAtEpochMillis INTEGER")
                db.execSQL("ALTER TABLE checkout_order_items ADD COLUMN expectedReportAtEpochMillis INTEGER")
                db.execSQL("ALTER TABLE checkout_order_items ADD COLUMN reportUri TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS selected_packages (packageId TEXT NOT NULL, addedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(packageId))")
                db.execSQL("CREATE TABLE IF NOT EXISTS checkout_orders (orderId TEXT NOT NULL, createdAtEpochMillis INTEGER NOT NULL, status TEXT NOT NULL, totalInPaise INTEGER NOT NULL, serverOrderId TEXT, serverMessage TEXT, PRIMARY KEY(orderId))")
                db.execSQL("CREATE TABLE IF NOT EXISTS checkout_order_items (orderId TEXT NOT NULL, itemId TEXT NOT NULL, itemType TEXT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL, priceInPaise INTEGER NOT NULL, PRIMARY KEY(orderId, itemType, itemId))")
            }
        }
    }
}
