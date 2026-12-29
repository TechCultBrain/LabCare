package com.example.labcare.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.feature.admin.ui.AdminScreen
import com.example.labcare.feature.admin.ui.AdminViewModel
import com.example.labcare.feature.admin.ui.AddEditTestScreen
import com.example.labcare.feature.admin.ui.AddEditPackageScreen
import com.example.labcare.data.catalog.TestEntity
import com.example.labcare.data.catalog.PackageEntity
import org.koin.androidx.compose.koinViewModel
import com.example.labcare.feature.auth.ui.ForgotPasswordScreen
import com.example.labcare.feature.auth.ui.LoginScreen
import com.example.labcare.feature.auth.ui.SignupScreen
import com.example.labcare.feature.cart.ui.CartScreen
import com.example.labcare.feature.catalog.ui.details.PackageDetailsScreen
import com.example.labcare.feature.catalog.ui.details.TestDetailsScreen
import com.example.labcare.feature.catalog.ui.packages.PackageListScreen
import com.example.labcare.feature.catalog.ui.tests.TestListScreen
import com.example.labcare.feature.home.ui.HomeScreen
import com.example.labcare.feature.home.ui.NotificationsScreen
import com.example.labcare.feature.home.ui.SearchScreen
import com.example.labcare.feature.myhealth.ui.MyHealthScreen
import com.example.labcare.feature.mytests.ui.MyTestsScreen
import com.example.labcare.feature.mytests.ui.BookingDetailsScreen
import com.example.labcare.feature.profile.ui.AboutScreen
import com.example.labcare.feature.profile.ui.AddressSettingsScreen
import com.example.labcare.feature.profile.ui.PrivacySettingsScreen
import com.example.labcare.feature.profile.ui.HelpScreen
import com.example.labcare.feature.profile.ui.ProfileScreen
import com.example.labcare.feature.profile.ui.SettingsScreen

private sealed interface AppRoute : NavKey {
    val title: String
}

private data object LoginRoute : AppRoute {
    override val title = "Login"
}

private data object SignupRoute : AppRoute {
    override val title = "Sign up"
}

private data object ForgotPasswordRoute : AppRoute {
    override val title = "Forgot password"
}

private data object HomeRoute : AppRoute {
    override val title = "Home"
}

private data object MyHealthRoute : AppRoute {
    override val title = "MyHealth"
}

private data object CartRoute : AppRoute {
    override val title = "Cart"
}

private data object MyTestsRoute : AppRoute {
    override val title = "MyTest"
}

private data object BookingDetailsRoute : AppRoute {
    override val title = "Booking details"
}

private data object ProfileRoute : AppRoute {
    override val title = "MyProfile"
}

private data object NotificationsRoute : AppRoute {
    override val title = "Notifications"
}

private data class AdminOrderDetailsRoute(val orderId: String) : AppRoute {
    override val title = "Order details"
}

private data object AdminRoute : AppRoute {
    override val title = "Admin"
}

private data object AddEditTestRoute : AppRoute {
    override val title = "Add/Edit Test"
}

private data object AddEditPackageRoute : AppRoute {
    override val title = "Add/Edit Package"
}

private data object SearchRoute : AppRoute {
    override val title = "Search"
}

private data object TestListRoute : AppRoute {
    override val title = "Tests"
}

private data object PackageListRoute : AppRoute {
    override val title = "Packages"
}

private data object TestDetailsRoute : AppRoute {
    override val title = "Test details"
}

private data object PackageDetailsRoute : AppRoute {
    override val title = "Package details"
}

private data object SettingsRoute : AppRoute {
    override val title = "Settings"
}

private data object AboutRoute : AppRoute {
    override val title = "About"
}

private data object HelpRoute : AppRoute {
    override val title = "Help"
}

private data object AddressSettingsRoute : AppRoute {
    override val title = "Addresses"
}

private data object PrivacySettingsRoute : AppRoute {
    override val title = "Privacy"
}

private fun AppRoute.icon(): ImageVector = when (this) {
    HomeRoute -> Icons.Rounded.Home
    MyHealthRoute -> Icons.Rounded.FavoriteBorder
    CartRoute -> Icons.Outlined.MedicalServices
    MyTestsRoute -> Icons.Outlined.Science
    ProfileRoute -> Icons.Outlined.AccountCircle
    else -> Icons.Outlined.Home
}

private val mainTabRoutes = listOf(
    HomeRoute,
    MyHealthRoute,
    CartRoute,
    MyTestsRoute,
    ProfileRoute
)

@Composable
fun AppNavHost(authRepository: AuthRepository) {
    val backStack: SnapshotStateList<AppRoute> = remember(authRepository) {
        mutableStateListOf<AppRoute>(
            if (authRepository.isAuthenticated.value) HomeRoute else LoginRoute
        )
    }
    val isAuthenticated by authRepository.isAuthenticated.collectAsStateWithLifecycle()
    var selectedTestId by remember { mutableStateOf("lipid-profile") }
    var selectedPackageId by remember { mutableStateOf("wellness-basic") }
    var selectedBooking by remember { mutableStateOf(Triple("", "", "")) }
    val currentRoute = backStack.lastOrNull() ?: LoginRoute

    LaunchedEffect(isAuthenticated) {
        val isAuthRoute = currentRoute in setOf(
            LoginRoute,
            SignupRoute,
            ForgotPasswordRoute
        )
        if (isAuthenticated && isAuthRoute) {
            backStack.clear()
            backStack.add(HomeRoute)
        } else if (!isAuthenticated && !isAuthRoute) {
            backStack.clear()
            backStack.add(LoginRoute)
        }
    }

    fun navigate(route: AppRoute) {
        backStack.add(route)
    }

    fun navigateToMain() {
        backStack.clear()
        backStack.add(HomeRoute)
    }

    Scaffold(
        bottomBar = {
            if (currentRoute in mainTabRoutes) {
                NavigationBar(tonalElevation = 8.dp, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    mainTabRoutes.forEach { route ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                backStack.clear()
                                backStack.add(route)
                            },
                            icon = {
                                Icon(
                                    imageVector = route.icon(),
                                    contentDescription = route.title
                                )
                            },
                            label = { Text(route.title) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = MaterialTheme.colorScheme.onPrimary, indicatorColor = MaterialTheme.colorScheme.secondary,)


                        )
                    }
                }
            }
        }
    ) { contentPadding ->
        NavDisplay(
            modifier = Modifier.padding(contentPadding),
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<LoginRoute> {
                    LoginScreen(
                        onLogin = ::navigateToMain,
                        onSignup = { navigate(SignupRoute) },
                        onForgotPassword = { navigate(ForgotPasswordRoute) },
                        onBackClick = { backStack.clear() }
                    )
                }
                entry<SignupRoute> {
                    SignupScreen(
                        onVerify = ::navigateToMain,
                        onLogin = { backStack.removeLastOrNull() }
                    )
                }
                entry<ForgotPasswordRoute> {
                    ForgotPasswordScreen(
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<HomeRoute> {
                    HomeScreen(
                        onNotifications = { navigate(NotificationsRoute) },
                        onSearch = { navigate(SearchRoute) },
                        onViewAllTests = { navigate(TestListRoute) },
                        onViewAllPackages = { navigate(PackageListRoute) },
                        onTestSelected = { testId ->
                            selectedTestId = testId
                            navigate(TestDetailsRoute)
                        },
                        onPackageSelected = { packageId ->
                            selectedPackageId = packageId
                            navigate(PackageDetailsRoute)
                        }
                    )
                }
                entry<MyHealthRoute> { MyHealthScreen() }
                entry<CartRoute> { CartScreen() }
                entry<MyTestsRoute> {
                    MyTestsScreen(onOpenBooking = { orderId, itemType, itemId ->
                        selectedBooking = Triple(orderId, itemType, itemId)
                        navigate(BookingDetailsRoute)
                    })
                }
                entry<BookingDetailsRoute> {
                    BookingDetailsScreen(
                        orderId = selectedBooking.first,
                        itemType = selectedBooking.second,
                        itemId = selectedBooking.third,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<ProfileRoute> {
                    ProfileScreen(
                        onAddress = { navigate(AddressSettingsRoute) },
                        onPrivacy = { navigate(PrivacySettingsRoute) },
                        onAbout = { navigate(AboutRoute) },
                        onHelp = { navigate(HelpRoute) },
                        onNotifications = { navigate(NotificationsRoute) },
                        onAdmin = { navigate(AdminRoute) }
                    )
                }

                var selectedTestToEdit by remember { mutableStateOf<TestEntity?>(null) }
                var selectedPackageToEdit by remember { mutableStateOf<PackageEntity?>(null) }
                val adminViewModel: AdminViewModel = koinViewModel()
                val catalogTests by adminViewModel.tests.collectAsStateWithLifecycle()

                entry<AdminOrderDetailsRoute> { route ->
                    com.example.labcare.feature.admin.ui.OrderDetailsRoute(
                        orderId = route.orderId,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<AdminRoute> {
                    AdminScreen(
                        onOpenOrder = { navigate(AdminOrderDetailsRoute(it)) },
                        onBack = { backStack.removeLastOrNull() },
                        onAddTest = {
                            selectedTestToEdit = null
                            navigate(AddEditTestRoute)
                        },
                        onEditTest = { test ->
                            selectedTestToEdit = test
                            navigate(AddEditTestRoute)
                        },
                        onAddPackage = {
                            selectedPackageToEdit = null
                            navigate(AddEditPackageRoute)
                        },
                        onEditPackage = { pkg ->
                            selectedPackageToEdit = pkg
                            navigate(AddEditPackageRoute)
                        },
                        viewModel = adminViewModel
                    )
                }

                entry<AddEditTestRoute> {
                    AddEditTestScreen(
                        testToEdit = selectedTestToEdit,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                entry<AddEditPackageRoute> {
                    AddEditPackageScreen(
                        packageToEdit = selectedPackageToEdit,
                        availableTests = catalogTests,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                entry<NotificationsRoute> {
                    NotificationsScreen(
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<SearchRoute> {
                    SearchScreen(
                        onTestSelected = { testId ->
                            selectedTestId = testId
                            navigate(TestDetailsRoute)
                        },
                        onBackClick = {
                            backStack.removeLastOrNull()
                        }
                    )
                }
                entry<TestListRoute> {
                    TestListScreen(
                        onTestSelected = { testId ->
                            selectedTestId = testId
                            navigate(TestDetailsRoute)
                        },
                        onOpenCart = { navigate(CartRoute) },
                        onBackClick = {
                            backStack.removeLastOrNull()

                        }
                    )
                }
                entry<PackageListRoute> {
                    PackageListScreen(
                        onPackageSelected = { packageId ->
                            selectedPackageId = packageId
                            navigate(PackageDetailsRoute)
                        },
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<TestDetailsRoute> {
                    TestDetailsScreen(
                        testId = selectedTestId,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenCart = { navigate(CartRoute) }
                    )
                }
                entry<PackageDetailsRoute> {
                    PackageDetailsScreen(
                        packageId = selectedPackageId,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenCart = { navigate(CartRoute) }
                    )
                }
                entry<SettingsRoute> {
                    SettingsScreen(
                        onLogout = {
                            authRepository.signOut()
                            backStack.clear()
                            backStack.add(LoginRoute)
                        }
                    )
                }
                entry<AddressSettingsRoute> {
                    AddressSettingsScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<PrivacySettingsRoute> {
                    PrivacySettingsScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<AboutRoute> {
                    AboutScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onHelp = { navigate(HelpRoute) }
                    )
                }
                entry<HelpRoute> {
                    HelpScreen(onBack = { backStack.removeLastOrNull() })
                }
            }
        )
    }
}
