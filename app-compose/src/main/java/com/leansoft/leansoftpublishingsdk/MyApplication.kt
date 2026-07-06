package com.leansoft.leansoftpublishingsdk

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.leansoft.ads.AdConfig
import com.leansoft.ads.AdManager
import com.leansoft.ads.AdsApplication
import com.leansoft.ads.tracking.LeansoftTracking
import com.leansoft.leansoftpublishingsdk.ads.AdPlacement
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : AdsApplication() {
    @Inject
    lateinit var adConfig: AdConfig

    override fun onCreate() {
        super.onCreate()
        LeansoftTracking.setIapUserState(LeansoftTracking.IapUserState.NEVER_PURCHASED)
        ProcessLifecycleOwner.get().lifecycle.addObserver(MyObserver(adConfig))
    }
}

class MyObserver(val adConfig: AdConfig) : DefaultLifecycleObserver {
    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        Log.d("App", "App in foreground")
        if (!AdManager.instance.checkCanShowAdResume()) return

        if (adConfig.enableAllAds() &&
            AdManager.instance.adEnablePlacement(AdPlacement.AOA_HOME.placement)
        ) {
            AdManager.instance.showAppOpenAd(AdPlacement.AOA_HOME.placement, null, true) {}
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        Log.d("App", "App in background")
    }
}
