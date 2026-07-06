package com.leansoft.leansoftpublishingsdk.native_list

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.leansoft.ads.AdManager
import com.leansoft.leansoftpublishingsdk.ads.AdPlacement
import com.leansoft.leansoftpublishingsdk.databinding.ActivityNativeListBinding

class NativeListActivity : AppCompatActivity() {
    val items = arrayListOf<Any>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mBinding = ActivityNativeListBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        for (i in 0..20) {
            items.add(i)
        }
        var start = 0
        val spacing = 4
        while (start<items.size){
            items.add(start,"${AdPlacement.NATIVE_LIST.placement}_$start")
            start += spacing + 1
        }
        mBinding.recyclerView.adapter = NativeListAdapter(items)
        mBinding.btnBack.setOnClickListener {
            finish()
        }
    }

    override fun onStop() {
        super.onStop()
        items.forEach {
            if (it is String){
                AdManager.instance.destroyNativeAd(it)
            }
        }
    }
}