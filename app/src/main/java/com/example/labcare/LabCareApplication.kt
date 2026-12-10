package com.example.labcare

import android.app.Application
import com.example.labcare.core.auth.AuthRepository
import com.example.labcare.core.auth.AuthSessionStore
import com.example.labcare.data.auth.FirebaseAuthRepository
import com.example.labcare.data.auth.SharedPreferencesAuthRepository
import com.example.labcare.data.catalog.LabCareDatabase
import com.example.labcare.data.catalog.RoomTestCatalogRepository
import com.example.labcare.data.catalog.CartRepository
import com.example.labcare.data.catalog.RoomCartRepository
import com.example.labcare.data.catalog.TestCatalogDao
import com.example.labcare.data.catalog.TestCatalogRepository
import com.example.labcare.data.catalog.UserProfileRepository
import com.example.labcare.data.catalog.RoomUserProfileRepository
import com.example.labcare.data.catalog.HomeContentRepository
import com.example.labcare.data.catalog.RoomHomeContentRepository
import com.example.labcare.feature.home.ui.HomeViewModel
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
    viewModelOf(::HomeViewModel)
    viewModelOf(::ProfileViewModel)
    single {
        Room.databaseBuilder(androidContext(), LabCareDatabase::class.java, "labcare.db")
            .addMigrations(
                LabCareDatabase.MIGRATION_1_2,
                LabCareDatabase.MIGRATION_2_3,
                LabCareDatabase.MIGRATION_3_4,
                LabCareDatabase.MIGRATION_4_5,
                LabCareDatabase.MIGRATION_5_6
            )
            .build()
    }
    single<TestCatalogDao> { get<LabCareDatabase>().testCatalogDao() }
    single<TestCatalogRepository> { RoomTestCatalogRepository(get()) }
    single<CartRepository> { RoomCartRepository(get(), get()) }
    single<HomeContentRepository> { RoomHomeContentRepository(get()) }
    single<UserProfileRepository> { RoomUserProfileRepository(get()) }
    single<AuthSessionStore> { SharedPreferencesAuthRepository(get()) }
    single<AuthRepository> { FirebaseAuthRepository(get(), get()) }
}

class LabCareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LabCareApplication)
            modules(appModule)
        }
    }
}
