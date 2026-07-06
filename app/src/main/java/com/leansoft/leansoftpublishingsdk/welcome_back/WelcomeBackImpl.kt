package com.leansoft.leansoftpublishingsdk.welcome_back

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.leansoft.ads.enums.AdStatus
import com.leansoft.ads.ui.welcome_back.LeansoftWelcomeBackInterface
import com.leansoft.ads.view.NativeAdViewContainer
import com.leansoft.leansoftpublishingsdk.databinding.FragmentWelcomeBackBinding
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WelcomeBackImpl @Inject constructor() : LeansoftWelcomeBackInterface() {

    private lateinit var binding: FragmentWelcomeBackBinding
    private var listener: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentWelcomeBackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnNext.setOnClickListener {
            listener?.invoke()
        }
    }

    override fun getNativeAdViewContainer(): NativeAdViewContainer {
        return binding.nativeAdViewContainer
    }

    override fun updateCountdownSecond(remainTime: Int) {
        binding.btnNext.text = if (remainTime > 0) {
            "Next (${remainTime}s)"
        } else {
            "Next"
        }
    }

    override fun updateEnableButtonNext(enable: Boolean) {
        binding.btnNext.isEnabled = enable
        binding.btnNext.alpha = if (enable) 1f else 0.5f
    }

    override fun registerGoToMainListener(listener: () -> Unit) {
        this.listener = listener
    }

    override fun getOnStatusChange(): ((AdStatus) -> Unit)? {
        return null
    }
}
