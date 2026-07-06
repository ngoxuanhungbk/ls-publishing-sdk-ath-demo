package com.leansoft.leansoftpublishingsdk.utils

import androidx.databinding.BindingAdapter
import com.leansoft.ads.view.BannerAdViewContainer
import com.leansoft.ads.view.NativeAdViewContainer

class BindingAdapter {
}

@BindingAdapter("native_ads_placement")
fun setNativeAdPlacement(view: NativeAdViewContainer, placement: String?) {
    view.adsPlacement = placement ?: ""
}

@BindingAdapter("banner_ads_placement")
fun setNativeAdPlacement(view: BannerAdViewContainer, placement: String?) {
    view.placement = placement ?: ""
}