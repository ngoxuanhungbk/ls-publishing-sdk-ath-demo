package com.leansoft.leansoftpublishingsdk.di

import android.content.Context
import com.leansoft.ads.AdConfig
import com.leansoft.ads.ui.language.LeansoftLanguageInterface
import com.leansoft.ads.ui.onboarding.LeansoftOnboardingInterface
import com.leansoft.ads.ui.splash.LeansoftSplashInterface
import com.leansoft.ads.ui.uninstall.LeansoftUninstallInterface
import com.leansoft.ads.ui.welcome_back.LeansoftWelcomeBackInterface
import com.leansoft.leansoftpublishingsdk.ads.AdConfigImpl
import com.leansoft.leansoftpublishingsdk.language.LanguageImpl
import com.leansoft.leansoftpublishingsdk.onboarding.OnboardingImpl
import com.leansoft.leansoftpublishingsdk.splash.SplashImpl
import com.leansoft.leansoftpublishingsdk.uninstall.UninstallImpl
import com.leansoft.leansoftpublishingsdk.utils.SharedPreferenceUtils
import com.leansoft.leansoftpublishingsdk.welcome_back.WelcomeBackImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    fun provideSplashInterface(): LeansoftSplashInterface = SplashImpl()

    @Provides
    fun provideLanguageInterface(): LeansoftLanguageInterface = LanguageImpl()

    @Provides
    fun provideOnboardingInterface(sharedPreferenceUtils: SharedPreferenceUtils): LeansoftOnboardingInterface = OnboardingImpl(sharedPreferenceUtils)

    @Provides
    fun provideAdConfig(): AdConfig = AdConfigImpl()

    @Provides
    @Singleton
    fun provideUninstallInterface(): LeansoftUninstallInterface = UninstallImpl()

    @Provides
    @Singleton
    fun provideWelcomeBackInterface(): LeansoftWelcomeBackInterface = WelcomeBackImpl()

    @Provides
    @Singleton
    fun provideSharePreferenceUtils(@ApplicationContext context: Context): SharedPreferenceUtils = SharedPreferenceUtils(context)
}