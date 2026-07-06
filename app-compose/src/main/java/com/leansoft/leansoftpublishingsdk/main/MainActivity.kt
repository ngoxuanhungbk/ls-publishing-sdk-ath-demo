package com.leansoft.leansoftpublishingsdk.main

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.leansoft.ads.AdManager
import com.leansoft.ads.enums.RatingResult
import com.leansoft.ads.tracking.LeansoftTracking
import com.leansoft.ads.ui.imagepicker.LeansoftImagePickerContract
import com.leansoft.ads.ui.imagepicker.LeansoftImagePickerOptions
import com.leansoft.ads.view.BannerAdViewContainer
import com.leansoft.ads.view.NativeAdViewContainer
import com.leansoft.leansoftpublishingsdk.R
import com.leansoft.leansoftpublishingsdk.ads.AdPlacement
import com.leansoft.leansoftpublishingsdk.native_list.NativeListActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LeansoftTracking.trackScreenShow(
            "home",
            "in-app",
            null,
            intent.getStringExtra("previous_screen"),
            null,
            null
        )

        AdManager.instance.preloadNativeAd(
            AdPlacement.NATIVE_HOME.placement,
            1,
            true
        )

        setContent {
            MaterialTheme {
                HomeScreen(
                    onShowInter = {
                        AdManager.instance.showInterAd(
                            AdPlacement.INTER_HOME.placement,
                            true,
                            true,
                            null
                        ) {
                            // callback
                        }
                    },
                    onShowAoa = {
                        AdManager.instance.showAppOpenAd(
                            AdPlacement.AOA_HOME.placement,
                            null,
                            true
                        ) {
                            // callback
                        }
                    },
                    onShowReward = {
                        AdManager.instance.showRewardAd(
                            AdPlacement.REWARD_HOME.placement,
                            true
                        ) {
                            // callback
                        }
                    },
                    onShowInterNative = {
                        AdManager.instance.showInterNativeAd(
                            AdPlacement.NATIVE_HOME.placement,
                            true,
                            true,
                            null
                        ) {
                            // callback
                        }
                    },
                    onShowRating = {
                        AdManager.instance.showRatingApp(supportFragmentManager) { ratingResult ->
                            when (ratingResult) {
                                RatingResult.CANCELED,
                                RatingResult.FEEDBACK,
                                RatingResult.SUCCESSFULLY,
                                RatingResult.ERROR -> {
                                    // callback
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

private enum class HomeAdSlot {
    NONE,
    NATIVE_MEDIUM,
    NATIVE_COLLAPSIBLE,
    BANNER
}

@Composable
private fun HomeScreen(
    onShowInter: () -> Unit,
    onShowAoa: () -> Unit,
    onShowReward: () -> Unit,
    onShowInterNative: () -> Unit,
    onShowRating: () -> Unit
) {
    val context = LocalContext.current
    var activeAdSlot by remember { mutableStateOf(HomeAdSlot.NONE) }
    val imagePickerLauncher = rememberLauncherForActivityResult(LeansoftImagePickerContract()) { uris ->
        Toast.makeText(context, "Selected ${uris.size} image(s)", Toast.LENGTH_SHORT).show()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Leansoft SDK Compose Demo",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                ActionButton("Show inter home", onShowInter)
                ActionButton("Show app open ad", onShowAoa)
                ActionButton("Show reward ad", onShowReward)
                ActionButton("Show native ad", onShowInterNative)
                ActionButton("Show native medium") {
                    AdManager.instance.destroyNativeAd(AdPlacement.NATIVE_HOME_COLLAP.placement)
                    AdManager.instance.destroyBannerAd(AdPlacement.BANNER_HOME.placement)
                    activeAdSlot = HomeAdSlot.NATIVE_MEDIUM
                }
                ActionButton("Show native collap") {
                    AdManager.instance.destroyNativeAd(AdPlacement.NATIVE_HOME_MEDIUM.placement)
                    AdManager.instance.destroyBannerAd(AdPlacement.BANNER_HOME.placement)
                    activeAdSlot = HomeAdSlot.NATIVE_COLLAPSIBLE
                }
                ActionButton("Show native list") {
                    context.startActivity(Intent(context, NativeListActivity::class.java))
                }
                ActionButton("Open select photo") {
                    imagePickerLauncher.launch(
                        LeansoftImagePickerOptions.builder()
                            .setAllowMultiple(false)
                            .setCropEnabled(true)
                            .setTitle("Select photo")
                            .setCropTitle("Crop image")
                            .setTrackingContext("home", "click", "add_photo_button")
                            .build()
                    )
                }
                ActionButton("Show banner") {
                    AdManager.instance.destroyNativeAd(AdPlacement.NATIVE_HOME_MEDIUM.placement)
                    AdManager.instance.destroyNativeAd(AdPlacement.NATIVE_HOME_COLLAP.placement)
                    activeAdSlot = HomeAdSlot.BANNER
                }
                ActionButton("Rate App", onShowRating)
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                when (activeAdSlot) {
                    HomeAdSlot.NONE -> Unit
                    HomeAdSlot.NATIVE_MEDIUM -> NativeAdContainer(
                        placement = AdPlacement.NATIVE_HOME_MEDIUM.placement,
                        layoutRes = R.layout.layout_native_medium
                    )
                    HomeAdSlot.NATIVE_COLLAPSIBLE -> NativeAdContainer(
                        placement = AdPlacement.NATIVE_HOME_COLLAP.placement,
                        layoutRes = R.layout.layout_native_collap,
                        reloadInterval = 10_000L
                    )
                    HomeAdSlot.BANNER -> BannerAdContainer(
                        placement = AdPlacement.BANNER_HOME.placement
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = text)
    }
}

@Composable
internal fun NativeAdContainer(
    placement: String,
    layoutRes: Int,
    modifier: Modifier = Modifier,
    collapsibleLayoutRes: Int = 0,
    reloadInterval: Long = 0L
) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            NativeAdViewContainer(context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                layoutNativeRes = layoutRes
                layoutNativeCollapsible = collapsibleLayoutRes
                this.reloadInterval = reloadInterval
                adsPlacement = placement
            }
        },
        update = { view ->
            view.layoutNativeRes = layoutRes
            view.layoutNativeCollapsible = collapsibleLayoutRes
            view.reloadInterval = reloadInterval
            if (view.adsPlacement != placement) {
                view.adsPlacement = placement
            }
        }
    )
}

@Composable
internal fun BannerAdContainer(
    placement: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            BannerAdViewContainer(context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                this.placement = placement
            }
        },
        update = { view ->
            if (view.placement != placement) {
                view.placement = placement
            }
        }
    )
}
