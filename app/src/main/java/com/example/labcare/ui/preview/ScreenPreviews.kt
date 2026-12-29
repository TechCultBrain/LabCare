package com.example.labcare.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.labcare.core.auth.AuthOperationResult
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.feature.auth.ui.ForgotPasswordScreen
import com.example.labcare.feature.auth.ui.LoginScreen
import com.example.labcare.feature.auth.ui.ResetPasswordScreen
import com.example.labcare.feature.auth.ui.SignupScreen
import com.example.labcare.feature.auth.ui.VerifyOtpScreen
import com.example.labcare.feature.auth.ui.VerifyScreen
import com.example.labcare.feature.auth.ui.ForgotPasswordViewModel
import com.example.labcare.feature.auth.ui.LoginViewModel
import com.example.labcare.feature.auth.ui.ResetPasswordViewModel
import com.example.labcare.feature.auth.ui.SignupViewModel
import com.example.labcare.feature.auth.ui.VerifyOtpViewModel
import com.example.labcare.feature.cart.ui.CartScreen
import com.example.labcare.feature.cart.ui.CartViewModel
import com.example.labcare.data.catalog.CartRepository
import com.example.labcare.data.catalog.CartItem
import com.example.labcare.data.catalog.CartItemType
import com.example.labcare.data.catalog.CheckoutReceipt
import com.example.labcare.feature.catalog.ui.details.PackageDetailsScreen
import com.example.labcare.feature.catalog.ui.details.TestDetailsScreen
import com.example.labcare.feature.catalog.ui.packages.PackageListScreen
import com.example.labcare.feature.catalog.ui.tests.TestListScreen
import com.example.labcare.feature.catalog.ui.tests.TestCatalogViewModel
import com.example.labcare.data.catalog.TestCatalogRepository
import com.example.labcare.data.catalog.SyncResult
import com.example.labcare.data.catalog.HomeContentRepository
import com.example.labcare.data.catalog.AdvertisementEntity
import com.example.labcare.data.catalog.PackageEntity
import com.example.labcare.data.catalog.TestEntity
import com.example.labcare.data.catalog.UserProfileEntity
import com.example.labcare.data.catalog.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import com.example.labcare.feature.home.ui.HomeScreen
import com.example.labcare.feature.home.ui.HomeViewModel
import com.example.labcare.feature.home.ui.NotificationViewModel
import com.example.labcare.feature.home.ui.NotificationsScreen
import com.example.labcare.feature.home.ui.SearchScreen
import com.example.labcare.feature.myhealth.ui.MyHealthScreen
import com.example.labcare.feature.mytests.ui.MyTestsScreen
import com.example.labcare.feature.mytests.ui.BookingDetailsScreen
import com.example.labcare.data.catalog.BookingRepository
import com.example.labcare.data.catalog.HealthReading
import com.example.labcare.data.catalog.HealthReadingDao
import com.example.labcare.data.catalog.HealthReadingRepository
import com.example.labcare.data.catalog.NotificationEntity
import com.example.labcare.data.catalog.NotificationDao
import com.example.labcare.data.catalog.NotificationRepository
import com.example.labcare.feature.myhealth.ui.MyHealthViewModel
import com.example.labcare.data.catalog.BookedItem
import com.example.labcare.data.catalog.CheckoutOrderEntity
import com.example.labcare.data.catalog.CheckoutOrderItemEntity
import com.example.labcare.feature.mytests.ui.MyTestsViewModel
import com.example.labcare.feature.profile.ui.AboutScreen
import com.example.labcare.feature.profile.ui.HelpScreen
import com.example.labcare.feature.profile.ui.ProfileScreen
import com.example.labcare.feature.profile.ui.ProfileViewModel
import com.example.labcare.feature.profile.ui.SettingsScreen
import com.example.labcare.ui.theme.LabCareTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private object PreviewCatalogRepository : TestCatalogRepository {
    private val previewTest = TestEntity("lipid-profile", "Lipid Profile", "", "Checks cholesterol levels.", listOf("Cholesterol", "HDL", "LDL", "Triglycerides"), 49900, "4 to 5 hours")
    override fun observeTests(): Flow<List<TestEntity>> = flowOf(listOf(previewTest))
    override fun observeTest(testId: String): Flow<TestEntity?> = flowOf(previewTest.takeIf { it.id == testId })
    override fun observeSelectedTests(): Flow<List<TestEntity>> = flowOf(emptyList())
    override suspend fun ensureSeedCatalog(): SyncResult = SyncResult.Success
    override suspend fun addToSelectedTests(testId: String) = Unit
    override suspend fun removeFromSelectedTests(testId: String) = Unit
    override suspend fun saveTest(test: TestEntity): SyncResult = SyncResult.Success
    override suspend fun deleteTest(testId: String): SyncResult = SyncResult.Success
}

private fun previewCatalogViewModel() = TestCatalogViewModel(PreviewCatalogRepository)

private object PreviewCartRepository : CartRepository {
    override fun observeCartItems(): Flow<List<CartItem>> = flowOf(
        listOf(CartItem("lipid-profile", CartItemType.TEST, "Lipid Profile", "Cholesterol • HDL • LDL", 49900))
    )
    override suspend fun addPackage(packageId: String) = Unit
    override suspend fun removeItem(type: CartItemType, itemId: String) = Unit
    override suspend fun checkout(items: List<CartItem>) = CheckoutReceipt("preview-order", 49900, "Saved on this device")
}

private fun previewCartViewModel() = CartViewModel(PreviewCartRepository)

private object PreviewHomeContentRepository : HomeContentRepository {
    private val packages = listOf(PackageEntity("wellness-basic", "Basic Wellness", "Routine health tests.", "", listOf("Lipid Profile"), 79900, "Within 24 hours"))
    override fun observeAdvertisements(): Flow<List<AdvertisementEntity>> = flowOf(
        listOf(AdvertisementEntity("home-wellness", "Care starts here", "Book your health tests with LabCare.", "Explore tests", "tests", "", 0))
    )
    override fun observePackages(): Flow<List<PackageEntity>> = flowOf(packages)
    override fun observePackage(packageId: String): Flow<PackageEntity?> = flowOf(packages.firstOrNull { it.id == packageId })
    override suspend fun ensureSeedHomeContent(): SyncResult = SyncResult.Success
    override suspend fun savePackage(pkg: PackageEntity): SyncResult = SyncResult.Success
    override suspend fun deletePackage(packageId: String): SyncResult = SyncResult.Success
    override suspend fun saveAdvertisement(ad: AdvertisementEntity): SyncResult = SyncResult.Success
    override suspend fun deleteAdvertisement(adId: String): SyncResult = SyncResult.Success
    override suspend fun seedFirestoreCollections(): SyncResult = SyncResult.Success
}

private object PreviewNotificationDao : NotificationDao {
    private val notifications = MutableStateFlow(
        listOf(
            NotificationEntity(title = "Welcome", message = "Welcome to LabCare!", timestampEpochMillis = System.currentTimeMillis(), isRead = false)
        )
    )
    override fun observeAll(): Flow<List<NotificationEntity>> = notifications
    override fun observeUnreadCount(): Flow<Int> = flowOf(1)
    override suspend fun insert(notification: NotificationEntity) {}
    override suspend fun insertAll(notifications: List<NotificationEntity>) {}
    override suspend fun markAsRead(id: String) {}
    override suspend fun markAllAsRead() {}
    override suspend fun delete(id: String) {}
    override suspend fun clearAll() {}
    override suspend fun count(): Int = 1
}

private val previewNotificationRepository = NotificationRepository(PreviewNotificationDao)

private fun previewHomeViewModel() = HomeViewModel(PreviewCatalogRepository, PreviewHomeContentRepository, previewNotificationRepository)

private fun previewNotificationViewModel() = NotificationViewModel(previewNotificationRepository)

private object PreviewUserProfileRepository : UserProfileRepository {
    private val profile = UserProfileEntity(name = "LabCare Member")
    override fun observeProfile(): Flow<UserProfileEntity?> = flowOf(profile)
    override suspend fun ensureProfile() = Unit
    override suspend fun saveProfile(profile: UserProfileEntity) = Unit
}

private object PreviewRemoteProfileRepository : com.example.labcare.data.catalog.ProfileRemoteRepository {
    override suspend fun syncAdminRole() = Unit
    override suspend fun uploadProfileImage(uri: android.net.Uri) = Unit
}

private fun previewProfileViewModel() = ProfileViewModel(PreviewUserProfileRepository, PreviewAuthRepository, PreviewRemoteProfileRepository)

private object PreviewBookingRepository : BookingRepository {
    override fun observeBookedItems(): Flow<List<BookedItem>> = flowOf(
        listOf(
            BookedItem(
                order = CheckoutOrderEntity(
                    orderId = "preview-order",
                    createdAtEpochMillis = System.currentTimeMillis() - 86400000L,
                    status = "BOOKED",
                    totalInPaise = 49900
                ),
                item = CheckoutOrderItemEntity(
                    orderId = "preview-order",
                    itemId = "lipid-profile",
                    itemType = "TEST",
                    name = "Lipid Profile",
                    description = "Checks cholesterol levels.",
                    priceInPaise = 49900,
                    status = "BOOKED",
                    sampleCollectedAtEpochMillis = System.currentTimeMillis() - 43200000L,
                    reportReadyAtEpochMillis = null,
                    expectedReportAtEpochMillis = System.currentTimeMillis() + 86400000L,
                    reportUri = null
                )
            )
        )
    )
}

private fun previewMyTestsViewModel() = MyTestsViewModel(PreviewBookingRepository)

private object PreviewHealthReadingDao : HealthReadingDao {
    private val readings = MutableStateFlow(
        listOf(
            HealthReading(type = "BP", value = 120.0, secondaryValue = 80.0, recordedAtEpochMillis = System.currentTimeMillis()),
            HealthReading(type = "GLUCOSE", value = 95.0, recordedAtEpochMillis = System.currentTimeMillis()),
            HealthReading(type = "TEMPERATURE", value = 98.6, recordedAtEpochMillis = System.currentTimeMillis()),
            HealthReading(type = "WATER", value = 1500.0, recordedAtEpochMillis = System.currentTimeMillis())
        )
    )
    override fun observeAll(): Flow<List<HealthReading>> = readings
    override suspend fun insert(reading: HealthReading) {
        readings.value = listOf(reading) + readings.value
    }
}

private val previewHealthReadingRepository = HealthReadingRepository(PreviewHealthReadingDao)

private fun previewMyHealthViewModel() = MyHealthViewModel(previewHealthReadingRepository)

private object PreviewAuthRepository : AuthRepository {
    private val authenticated = MutableStateFlow(false)
    override val isAuthenticated: StateFlow<Boolean> = authenticated
    override val shouldRememberSession: Boolean = true

    override fun setShouldRememberSession(shouldRemember: Boolean) = Unit

    override suspend fun signIn(
        email: String,
        password: String,
        shouldRememberSession: Boolean
    ) =
        AuthOperationResult.Success

    override suspend fun createAccount(email: String, password: String) =
        AuthOperationResult.Success

    override suspend fun sendPasswordResetEmail(email: String) =
        AuthOperationResult.Success

    override suspend fun signInWithGoogleIdToken(
        idToken: String,
        shouldRememberSession: Boolean
    ) = AuthOperationResult.Success

    override suspend fun adminLogin() = AuthOperationResult.Success

    override fun signOut() {
        authenticated.value = false
    }
}

private fun previewLoginViewModel() = LoginViewModel(PreviewAuthRepository, PreviewRemoteProfileRepository)

@Preview(showBackground = true, name = "Login")
@Composable
private fun LoginScreenPreview() {
    LabCareTheme {
        LoginScreen(
            onBackClick = {},
            onLogin = {},
            onSignup = {},
            onForgotPassword = {},
            viewModel = previewLoginViewModel()
        )
    }
}

@Preview(showBackground = true, name = "Signup")
@Composable
private fun SignupScreenPreview() {
    LabCareTheme {
        SignupScreen(
            onVerify = {},
            onLogin = {},

            viewModel = SignupViewModel(PreviewAuthRepository)
        )
    }
}

@Preview(showBackground = true, name = "Verify")
@Composable
private fun VerifyScreenPreview() {
    LabCareTheme {
        VerifyScreen(onComplete = {})
    }
}

@Preview(showBackground = true, name = "Forgot password")
@Composable
private fun ForgotPasswordScreenPreview() {
    LabCareTheme {
        ForgotPasswordScreen(
            onBack = {},
            viewModel = ForgotPasswordViewModel(PreviewAuthRepository)
        )
    }
}

@Preview(showBackground = true, name = "Verify OTP")
@Composable
private fun VerifyOtpScreenPreview() {
    LabCareTheme {
        VerifyOtpScreen(
            onVerify = {},
            onResend = {},
            onBack = {},
            viewModel = VerifyOtpViewModel()
        )
    }
}

@Preview(showBackground = true, name = "Reset password")
@Composable
private fun ResetPasswordScreenPreview() {
    LabCareTheme {
        ResetPasswordScreen(
            onPasswordReset = {},
            onBack = {},
            viewModel = ResetPasswordViewModel()
        )
    }
}

@Preview(showBackground = true, name = "Cart")
@Composable
private fun CartScreenPreview() {
    LabCareTheme { CartScreen(viewModel = previewCartViewModel()) }
}

@Preview(showBackground = true, name = "Test details")
@Composable
private fun TestDetailsScreenPreview() {
    LabCareTheme { TestDetailsScreen(testId = "lipid-profile", onBack = {}, onOpenCart = {}, viewModel = previewCatalogViewModel()) }
}

@Preview(showBackground = true, name = "Package details")
@Composable
private fun PackageDetailsScreenPreview() {
    LabCareTheme { PackageDetailsScreen(packageId = "wellness-basic", onBack = {}, onOpenCart = {}, viewModel = previewHomeViewModel(), cartViewModel = previewCartViewModel()) }
}

@Preview(showBackground = true, name = "Test list")
@Composable
private fun TestListScreenPreview() {
    LabCareTheme { TestListScreen(onTestSelected = {}, onOpenCart = {}, onBackClick = {}, viewModel = previewCatalogViewModel()) }
}

@Preview(showBackground = true, name = "Package list")
@Composable
private fun PackageListScreenPreview() {
    LabCareTheme { PackageListScreen(onPackageSelected = {}, onBack = {}, viewModel = previewHomeViewModel(), cartViewModel = previewCartViewModel()) }
}

@Preview(showBackground = true, name = "Home")
@Composable
private fun HomeScreenPreview() {
    LabCareTheme {
        com.example.labcare.feature.home.ui.HomeScreenContent(
            advertisements = listOf(
                AdvertisementEntity("home-wellness", "Care starts here", "Book your health tests with LabCare.", "Explore tests", "tests", "", 0),
                AdvertisementEntity("home-checkup", "Routine care", "Explore packages for your regular checkup.", "View packages", "packages", "", 1)
            ),
            tests = listOf(
                TestEntity("lipid-profile", "Lipid Profile", "", "Cholesterol and triglycerides.", listOf("Cholesterol,blood,"), 49900, "4 to 5 hours"),
                TestEntity("cbc", "Complete Blood Count", "", "Blood cell count.", listOf("CBC,test"), 35000, "6 to 8 hours"),
                TestEntity("thyroid-profile", "Thyroid Profile", "", "Thyroid hormone levels.", listOf("TSH"), 55000, "Within 24 hours")
            ),
            packages = listOf(
                PackageEntity("wellness-basic", "Basic Wellness", "Routine health tests.", "", listOf("CBC", "Lipid Profile"), 79900, "Within 24 hours"),
                PackageEntity("heart-care", "Heart Care", "Heart health markers.", "", listOf("Lipid Profile"), 99900, "Within 24 hours"),
                PackageEntity("thyroid-care", "Thyroid Care", "Thyroid markers.", "", listOf("Thyroid Profile"), 89900, "Within 24 hours")
            ),
            onNotifications = {},
            onSearch = {},
            onViewAllTests = {},
            onViewAllPackages = {},
            onTestSelected = {},
            onPackageSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "Notifications")
@Composable
private fun NotificationsScreenPreview() {
    LabCareTheme { NotificationsScreen(onBack = {}, viewModel = previewNotificationViewModel()) }
}

@Preview(showBackground = true, name = "Search")
@Composable
private fun SearchScreenPreview() {
    LabCareTheme { SearchScreen(viewModel = previewCatalogViewModel(), onBackClick = {}) }
}

@Preview(showBackground = true, name = "My health")
@Composable
private fun MyHealthScreenPreview() {
    LabCareTheme { MyHealthScreen(viewModel = previewMyHealthViewModel()) }
}

@Preview(showBackground = true, name = "My tests")
@Composable
private fun MyTestsScreenPreview() {
    LabCareTheme { MyTestsScreen(viewModel = previewMyTestsViewModel()) }
}

@Preview(showBackground = true, name = "Booking details")
@Composable
private fun BookingDetailsScreenPreview() {
    LabCareTheme {
        BookingDetailsScreen(
            orderId = "preview-order",
            itemType = "TEST",
            itemId = "lipid-profile",
            onBack = {},
            viewModel = previewMyTestsViewModel()
        )
    }
}

@Preview(showBackground = true, name = "Profile")
@Composable
private fun ProfileScreenPreview() {
    LabCareTheme {
        ProfileScreen(
            onAddress = {},
            onPrivacy = {},
            onAbout = {},
            onHelp = {},
            onNotifications = {},



            viewModel = previewProfileViewModel()
        )
    }
}

@Preview(showBackground = true, name = "Settings")
@Composable
private fun SettingsScreenPreview() {
    LabCareTheme { SettingsScreen() }
}

@Preview(showBackground = true, name = "About")
@Composable
private fun AboutScreenPreview() {
    LabCareTheme { AboutScreen(onBack = {}, onHelp = {}) }
}

@Preview(showBackground = true, name = "Help")
@Composable
private fun HelpScreenPreview() {
    LabCareTheme { HelpScreen(onBack = {}) }
}
