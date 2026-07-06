package com.leansoft.leansoftpublishingsdk.onboarding

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.leansoft.ads.enums.AdStatus
import com.leansoft.ads.ui.onboarding.LeansoftOnboardingInterface
import com.leansoft.ads.utils.LeansoftAdPlacement
import com.leansoft.ads.utils.LeansoftAdPlacementKt
import com.leansoft.ads.view.NativeAdViewContainer
import com.leansoft.leansoftpublishingsdk.R
import com.leansoft.leansoftpublishingsdk.databinding.FragmentOnboardingNativeFullBinding
import com.leansoft.leansoftpublishingsdk.databinding.FragmentOnboardingPageBinding
import com.leansoft.leansoftpublishingsdk.utils.LocaleUtils
import com.leansoft.leansoftpublishingsdk.utils.SharedPreferenceUtils
import javax.inject.Inject
import javax.inject.Singleton

val leansofttNativeFullPlacements = LeansoftAdPlacementKt.getLeansofttNativeFullPlacements()

@Singleton
class OnboardingImpl @Inject constructor(private val sharedPreferenceUtils: SharedPreferenceUtils) : LeansoftOnboardingInterface() {

    private val bindingMapper: HashMap<LeansoftAdPlacement, ViewBinding> = HashMap()
    private val statusChangeMapper: HashMap<LeansoftAdPlacement, (AdStatus) -> Unit?> = HashMap()
    private val onClickNextMapper: HashMap<LeansoftAdPlacement, () -> Unit> =
        HashMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
        placement: LeansoftAdPlacement
    ): View {
        if (leansofttNativeFullPlacements.contains(placement)) {
            val binding = FragmentOnboardingNativeFullBinding.inflate(inflater, container, false)
            bindingMapper[placement] = binding
            return binding.root
        }
        val binding = FragmentOnboardingPageBinding.inflate(inflater, container, false)
        bindingMapper[placement] = binding
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
        placement: LeansoftAdPlacement
    ) {
        if (leansofttNativeFullPlacements.contains(placement)) {
            (bindingMapper[placement] as FragmentOnboardingNativeFullBinding).let {
                it.btnClose.setOnClickListener {
                    onClickNextMapper[placement]?.invoke()
                }
            }
        } else {
            val binding = bindingMapper[placement] as FragmentOnboardingPageBinding
            binding.btnNext.setOnClickListener {
                onClickNextMapper[placement]?.invoke()
            }
            when(placement){
                LeansoftAdPlacement.NATIVE_OBD_1 -> {
                    binding.imgCover.setImageResource(R.drawable.img_ob1)
                    binding.tvTitle.text = LocaleUtils.getString(view.context,R.string.onboarding_title_1,sharedPreferenceUtils.getLanguageCode())
                    binding.tvDesc.text = LocaleUtils.getString(view.context,R.string.onboarding_desc_1,sharedPreferenceUtils.getLanguageCode())
                }
                LeansoftAdPlacement.NATIVE_OBD_2 -> {
                    binding.imgCover.setImageResource(R.drawable.img_ob2)
                    binding.tvTitle.text = LocaleUtils.getString(view.context,R.string.onboarding_title_2,sharedPreferenceUtils.getLanguageCode())
                    binding.tvDesc.text = LocaleUtils.getString(view.context,R.string.onboarding_desc_2,sharedPreferenceUtils.getLanguageCode())
                }
                LeansoftAdPlacement.NATIVE_OBD_3 -> {
                    binding.imgCover.setImageResource(R.drawable.img_ob3)
                    binding.tvTitle.text = LocaleUtils.getString(view.context,R.string.onboarding_title_3,sharedPreferenceUtils.getLanguageCode())
                    binding.tvDesc.text = LocaleUtils.getString(view.context,R.string.onboarding_desc_3,sharedPreferenceUtils.getLanguageCode())
                }
                LeansoftAdPlacement.NATIVE_OBD_4 -> {
                    binding.imgCover.setImageResource(R.drawable.img_ob3)
                    binding.tvTitle.text = LocaleUtils.getString(view.context,R.string.onboarding_title_3,sharedPreferenceUtils.getLanguageCode())
                    binding.tvDesc.text = LocaleUtils.getString(view.context,R.string.onboarding_desc_3,sharedPreferenceUtils.getLanguageCode())
                }
                else -> {}
            }
        }
    }

    override fun getNativeAdContainer(placement: LeansoftAdPlacement): NativeAdViewContainer {
        if (leansofttNativeFullPlacements.contains(placement)) {
            return (bindingMapper[placement] as FragmentOnboardingNativeFullBinding).nativeAdViewContainer
        } else {
            return (bindingMapper[placement] as FragmentOnboardingPageBinding).nativeAdViewContainer
        }
    }

    override fun registerNextClick(
        placement: LeansoftAdPlacement,
        listener: () -> Unit
    ) {
        onClickNextMapper[placement] = listener
    }

    override fun updateUI(
        placement: LeansoftAdPlacement,
        needEasy: Boolean
    ) {
    }

    override fun getOnStatusChange(p0: LeansoftAdPlacement): ((AdStatus) -> Unit?)? {
        if (statusChangeMapper[p0] == null){
            statusChangeMapper[p0] = {status->
                Log.d("OnStatusChange",status.toString())
                //TODO thay doi trang thai o day
                null
            }
        }
        return statusChangeMapper[p0]
    }
}
