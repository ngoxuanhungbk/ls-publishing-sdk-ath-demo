package com.leansoft.leansoftpublishingsdk.uninstall

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.leansoft.ads.ui.uninstall.LeansoftUninstallInterface
import com.leansoft.ads.view.NativeAdViewContainer
import com.leansoft.leansoftpublishingsdk.databinding.FragmentUninstallBinding
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UninstallImpl @Inject constructor() : LeansoftUninstallInterface {

    private lateinit var mBinding: FragmentUninstallBinding
    private var listener: ((Bundle) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding = FragmentUninstallBinding.inflate(inflater, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mBinding.btnTryAgain.setOnClickListener {
            listener?.invoke(Bundle())
        }
    }

    override fun getNativeAdViewContainer(): NativeAdViewContainer {
        return mBinding.nativeAdViewContainer
    }

    override fun registerGoToMainListener(listener: (Bundle) -> Unit) {
        this.listener = listener
    }
}