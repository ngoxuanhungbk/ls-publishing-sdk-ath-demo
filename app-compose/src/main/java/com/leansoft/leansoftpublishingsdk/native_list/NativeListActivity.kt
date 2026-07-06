package com.leansoft.leansoftpublishingsdk.native_list

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leansoft.ads.AdManager
import com.leansoft.leansoftpublishingsdk.R
import com.leansoft.leansoftpublishingsdk.ads.AdPlacement
import com.leansoft.leansoftpublishingsdk.main.NativeAdContainer

class NativeListActivity : AppCompatActivity() {
    private val items = arrayListOf<Any>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        items.clear()
        for (i in 0..20) {
            items.add(i)
        }
        var start = 0
        val spacing = 4
        while (start < items.size) {
            items.add(start, "${AdPlacement.NATIVE_LIST.placement}_$start")
            start += spacing + 1
        }

        setContent {
            MaterialTheme {
                NativeListScreen(
                    items = items,
                    onBack = { finish() }
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        items.forEach {
            if (it is String) {
                AdManager.instance.destroyNativeAd(it)
            }
        }
    }
}

@Composable
private fun NativeListScreen(
    items: List<Any>,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(text = "Back")
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = items,
                    key = { item -> item.toString() }
                ) { item ->
                    if (item is String) {
                        NativeAdContainer(
                            placement = item,
                            layoutRes = R.layout.layout_native_medium,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    } else {
                        Text(
                            text = "Item at $item",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
