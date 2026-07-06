package com.leansoft.leansoftpublishingsdk

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import com.leansoft.ads.AdManager
import com.leansoft.ads.tracking.LeansoftTracking
import com.leansoft.ads.ui.activity.LeansoftSplashActivity
import com.leansoft.ads.utils.FirebaseMgr
import com.leansoft.leansoftpublishingsdk.main.MainActivity
import com.leansoft.leansoftpublishingsdk.utils.SharedPreferenceUtils
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : LeansoftSplashActivity() {

    @Inject
    lateinit var sharedPreferenceUtils: SharedPreferenceUtils

    override fun loadedRemoteConfig(isSuccess: Boolean) {

    }

    override fun finishOnboarding(bundle: Bundle) {
        startActivity(Intent(this, MainActivity::class.java).putExtras(bundle))
        finish()
    }

    override fun setLanguage(languageCode: String) {
        sharedPreferenceUtils.setLanguageCode(languageCode)
        LeansoftTracking.setLanguageSelected(languageCode)
    }

    override fun getRemoteConfigDefault(): Int {
        return R.xml.remote_config_defaults
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun attachBaseContext(newBase: Context) {
        val resources: Resources = newBase.resources
        val languageCode = SharedPreferenceUtils(newBase).getLanguageCode()
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        Locale.setDefault(locale)
        val config: Configuration = resources.configuration
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }
}
