package com.leansoft.leansoftpublishingsdk.language

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leansoft.leansoftpublishingsdk.databinding.ItemLanguageBinding

class LanguageAdapter(val items: List<LanguageModel>,val onItemClick:(LanguageModel)-> Unit,var selectedLanguageCode: String = "") :
    RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun updateLanguageSelected(code: String){
        selectedLanguageCode = code
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        return ViewHolder(
            ItemLanguageBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = items[position]
        holder.binding.tvlag.text = item.display
        holder.binding.icFlag.setImageResource(item.flag)
        holder.binding.ivSelect.isSelected = item.code == selectedLanguageCode
        holder.itemView.setOnClickListener {
            if (selectedLanguageCode.isNotEmpty()){
                updateLanguageSelected(item.code)
            }
            onItemClick.invoke(item)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class ViewHolder(val binding: ItemLanguageBinding) : RecyclerView.ViewHolder(binding.root)
}