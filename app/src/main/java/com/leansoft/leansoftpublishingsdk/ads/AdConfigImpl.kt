package com.leansoft.leansoftpublishingsdk.ads

import com.leansoft.ads.AdConfig
import com.leansoft.leansoftpublishingsdk.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdConfigImpl @Inject constructor() : AdConfig() {

    override fun adUnitPlacement(p0: String): List<String?> {
        if (p0.startsWith(AdPlacement.NATIVE_LIST.placement)){
            return super.adUnitPlacement(AdPlacement.NATIVE_LIST.placement)
        }
        return super.adUnitPlacement(p0)
    }

    override fun adEnablePlacement(p0: String): Boolean {
        if (p0.startsWith(AdPlacement.NATIVE_LIST.placement)){
            return super.adEnablePlacement(AdPlacement.NATIVE_LIST.placement)
        }
        return super.adEnablePlacement(p0)
    }

    override fun getLayoutLoading(): Int {
        return R.layout.dialog_loading_ad
    }

    override fun logAdRevenueToFirebase(): Boolean {
        return true // return true để log revenue vào firebase
    }
}