package com.leansoft.leansoftpublishingsdk.native_list

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leansoft.leansoftpublishingsdk.databinding.ItemExampleListBinding
import com.leansoft.leansoftpublishingsdk.databinding.ItemNativeListBinding

class NativeListAdapter(val items: List<Any>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        if (viewType == 0) {
            return NativeAdHolder(
                ItemNativeListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        } else {
            return ItemExampleHolder(
                ItemExampleListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }
    }

    override fun getItemViewType(position: Int): Int {
        val item = items[position]
        if (item is String) {
            return 0
        }
        return 1
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val item = items[position]
        if (item is String){
            (holder as NativeAdHolder).binding.nativeAdViewContainer.adsPlacement = item
        } else {
            (holder as ItemExampleHolder).binding.tvTitle.text = "Item at $item"
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class NativeAdHolder(val binding: ItemNativeListBinding) :
        RecyclerView.ViewHolder(binding.root) {

    }

    class ItemExampleHolder(val binding: ItemExampleListBinding) :
        RecyclerView.ViewHolder(binding.root) {

    }
}