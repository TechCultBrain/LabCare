package com.example.labcare

import android.app.Application
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.core.auth.AuthSessionStore
import com.example.labcare.data.auth.FirebaseAuthRepository
import com.example.labcare.data.auth.SharedPreferencesAuthRepository
import com.example.labcare.data.catalog.LabCareDatabase
import com.example.labcare.data.catalog.FirestoreCatalogSync
import com.example.labcare.data.catalog.FirestoreUserSync
import com.example.labcare.data.catalog.HealthReadingRepository
import com.example.labcare.data.catalog.NotificationRepository
import com.example.labcare.feature.myhealth.ui.MyHealthViewModel
import com.example.labcare.feature.home.ui.NotificationViewModel
import com.example.labcare.data.catalog.TestCatalogRepositoryImpl
import com.example.labcare.data.catalog.CartRepository
import com.example.labcare.data.catalog.RoomCartRepository
import com.example.labcare.data.catalog.BookingRepository
import com.example.labcare.data.catalog.RoomBookingRepository
import com.example.labcare.feature.mytests.ui.MyTestsViewModel
import com.example.labcare.data.catalog.TestCatalogDao
import com.example.labcare.data.catalog.TestCatalogRepository
import com.example.labcare.data.catalog.UserProfileRepository
import com.example.labcare.data.catalog.RoomUserProfileRepository
import com.example.labcare.data.catalog.HomeContentRepository
import com.example.labcare.data.catalog.HomeContentRepositoryImpl
import com.example.labcare.feature.home.ui.HomeViewModel
import com.example.labcare.feature.admin.ui.AdminViewModel
import com.example.labcare.feature.admin.ui.CatalogEditorViewModel
import com.example.labcare.feature.admin.ui.OrdersViewModel
import com.example.labcare.feature.admin.ui.OrderDetailsViewModel
import com.example.labcare.feature.profile.ui.ProfileViewModel
import com.example.labcare.feature.catalog.ui.tests.TestCatalogViewModel
import com.example.labcare.feature.cart.ui.CartViewModel
import androidx.room.Room
import com.example.labcare.feature.auth.ui.LoginViewModel
import com.example.labcare.feature.auth.ui.SignupViewModel
import com.example.labcare.feature.auth.ui.ForgotPasswordViewModel
import com.example.labcare.feature.auth.ui.VerifyOtpViewModel
import com.example.labcare.feature.auth.ui.ResetPasswordViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val appModule = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::SignupViewModel)
    viewModelOf(::ForgotPasswordViewModel)
    viewModelOf(::VerifyOtpViewModel)
    viewModelOf(::ResetPasswordViewModel)
    viewModelOf(::TestCatalogViewModel)
    viewModelOf(::CartViewModel)
    viewModelOf(::MyTestsViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::MyHealthViewModel)
    viewModelOf(::NotificationViewModel)
    viewModelOf(::AdminViewModel)
    viewModelOf(::CatalogEditorViewModel)
    viewModelOf(::OrdersViewModel)
    viewModelOf(::OrderDetailsViewModel)
    single {
        Room.databaseBuilder(androidContext(), LabCareDatabase::class.java, "labcare.db")
            .addMigrations(
                LabCareDatabase.MIGRATION_1_2,
                LabCareDatabase.MIGRATION_2_3,
                LabCareDatabase.MIGRATION_3_4,
                LabCareDatabase.MIGRATION_4_5,
                LabCareDatabase.MIGRATION_5_6,
                LabCareDatabase.MIGRATION_6_7,
                LabCareDatabase.MIGRATION_7_8,
                LabCareDatabase.MIGRATION_8_9,
                LabCareDatabase.MIGRATION_9_10,
                LabCareDatabase.MIGRATION_10_11,
                LabCareDatabase.MIGRATION_11_12,
                LabCareDatabase.MIGRATION_12_13
            )
            .build()
    }
    single<TestCatalogDao> { get<LabCareDatabase>().testCatalogDao() }
    single { FirestoreCatalogSync(get()) }
    single { FirestoreUserSync(get()) }
    single { HealthReadingRepository(get<LabCareDatabase>().healthReadingDao()) }
    single { NotificationRepository(get<LabCareDatabase>().notificationDao()) }
    single<TestCatalogRepository> { TestCatalogRepositoryImpl(get()) }
    single<com.example.labcare.data.catalog.OrderRepository> {
        com.example.labcare.data.catalog.FirestoreOrderRepository(
            androidContext(),
            com.google.firebase.firestore.FirebaseFirestore.getInstance(),
            com.google.firebase.storage.FirebaseStorage.getInstance()
        )
    }
    single<CartRepository> { RoomCartRepository(get(), get()) }
    single<BookingRepository> { RoomBookingRepository(get()) }
    single<HomeContentRepository> { HomeContentRepositoryImpl(get()) }
    single<UserProfileRepository> { RoomUserProfileRepository(get()) }
    single<com.example.labcare.data.catalog.ProfileRemoteRepository> {
        com.example.labcare.data.catalog.FirebaseProfileRemoteRepository(
            com.google.firebase.auth.FirebaseAuth.getInstance(),
            com.google.firebase.firestore.FirebaseFirestore.getInstance(),
            com.google.firebase.storage.FirebaseStorage.getInstance(), get()
        )
    }
    single<AuthSessionStore> { SharedPreferencesAuthRepository(get()) }
    single<AuthRepository> { FirebaseAuthRepository(get(), get()) }
}

class LabCareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val koinApplication = startKoin {
            androidContext(this@LabCareApplication)
            modules(appModule)
        }
        koinApplication.koin.get<FirestoreCatalogSync>().begin()
        koinApplication.koin.get<FirestoreUserSync>().begin()
    }
}
