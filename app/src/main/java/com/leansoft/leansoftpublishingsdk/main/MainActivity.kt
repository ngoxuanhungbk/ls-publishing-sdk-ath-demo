package com.leansoft.leansoftpublishingsdk.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import com.leansoft.ads.AdManager
import com.leansoft.ads.enums.RatingResult
import com.leansoft.ads.tracking.LeansoftTracking
import com.leansoft.ads.ui.imagepicker.LeansoftImagePickerContract
import com.leansoft.ads.ui.imagepicker.LeansoftImagePickerOptions
import com.leansoft.leansoftpublishingsdk.R
import com.leansoft.leansoftpublishingsdk.ads.AdPlacement
import com.leansoft.leansoftpublishingsdk.databinding.ActivityMainBinding
import com.leansoft.leansoftpublishingsdk.native_list.NativeListActivity

class MainActivity : AppCompatActivity() {
    private lateinit var imagePickerLauncher: ActivityResultLauncher<LeansoftImagePickerOptions>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerForActivityResult(LeansoftImagePickerContract()) { uris ->
            Toast.makeText(this, "Selected ${uris.size} image(s)", Toast.LENGTH_SHORT).show()
        }
        val mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        LeansoftTracking.trackScreenShow(
            "home",
            "in-app",
            null,
            intent.getStringExtra("previous_screen"),
            null,
            null
        )
        AdManager.instance.preloadNativeAd(
            AdPlacement.NATIVE_HOME.placement, // vị trí show ads
            1,                                 // số lượng cần load trước
            true                               // true: force load dù trong store vẫn còn, false(default): nếu trong store đã có đủ ad thì không load
        )
        mBinding.btnHomeInter.setOnClickListener {
            AdManager.instance.showInterAd(
                AdPlacement.INTER_HOME.placement,
                true, // true: bỏ qua bộ đếm interval, false có check bộ đếm interval
                true, // true: show dialog loading khi chưa load xong ad, false: không show
                null, // timeout, nếu trong khoảng thời gian này ad không load được thì bỏ qua (null mặc định theo config)
            ) { showed ->
                // callback
            }
        }
        mBinding.btnHomeAoa.setOnClickListener {
            AdManager.instance.showAppOpenAd(
                AdPlacement.AOA_HOME.placement,
                null, // timeout, nếu trong khoảng thời gian này ad không load được thì bỏ qua (null mặc định theo config)
                true, // true: show dialog loading khi chưa load xong ad, false: không show
            ) { showed ->
                // callback
            }
        }
        mBinding.btnHomeReward.setOnClickListener {
            AdManager.instance.showRewardAd(
                AdPlacement.REWARD_HOME.placement,
                true, // true: show dialog loading khi chưa load xong ad, false: không show
            ) { showed ->
                // callback
            }
        }
        mBinding.btnHomeNative.setOnClickListener {
            AdManager.instance.showInterNativeAd(
                AdPlacement.NATIVE_HOME.placement,
                true, // true: bỏ qua bộ đếm interval, false có check bộ đếm interval
                true, // true: show dialog loading khi chưa load xong ad, false: không show
                null, // timeout, nếu trong khoảng thời gian này ad không load được thì bỏ qua (null mặc định theo config)
            ) { showed ->
                // callback
            }
        }
        mBinding.btnRate.setOnClickListener {
            AdManager.instance.showRatingApp(supportFragmentManager){ratingResult ->
                when(ratingResult){
                    RatingResult.CANCELED -> {
                        // user cancel
                    }
                    RatingResult.FEEDBACK -> {
                        // user chọn rate dưới 5* -> chuyển sang feedback về firebase
                    }
                    RatingResult.SUCCESSFULLY -> {
                        // user rate thành công, lưu lại để ko show popup rate nữa
                    }
                    RatingResult.ERROR -> {
                        // có lỗi khi dùng in-app rate của google
                    }
                }
            }
        }
        mBinding.btnNativeCollap.setOnClickListener {
            AdManager.instance.destroyNativeAd(AdPlacement.NATIVE_HOME_MEDIUM.placement)
            mBinding.nativeAdViewContainer.visibility = View.GONE
            mBinding.nativeAdViewContainerCollap.visibility = View.VISIBLE
            mBinding.bannerAdViewContainer.visibility = View.GONE
            mBinding.nativeAdViewContainerCollap.adsPlacement =
                AdPlacement.NATIVE_HOME_COLLAP.placement
        }
        mBinding.btnNativeMedium.setOnClickListener {
            AdManager.instance.destroyNativeAd(AdPlacement.NATIVE_HOME_COLLAP.placement)
            mBinding.nativeAdViewContainer.visibility = View.VISIBLE
            mBinding.nativeAdViewContainerCollap.visibility = View.GONE
            mBinding.bannerAdViewContainer.visibility = View.GONE
            mBinding.nativeAdViewContainer.adsPlacement = AdPlacement.NATIVE_HOME_MEDIUM.placement
        }
        mBinding.btnBanner.setOnClickListener {
            AdManager.instance.destroyBannerAd(AdPlacement.BANNER_HOME.placement)
            mBinding.bannerAdViewContainer.visibility = View.VISIBLE
            mBinding.nativeAdViewContainer.visibility = View.GONE
            mBinding.nativeAdViewContainerCollap.visibility = View.GONE
            mBinding.bannerAdViewContainer.placement = AdPlacement.BANNER_HOME.placement
        }
        mBinding.btnNativeList.setOnClickListener {
            startActivity(Intent(this, NativeListActivity::class.java))
        }
        mBinding.btnSelectPhoto.setOnClickListener {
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
    }
}
