package com.sym.path.etic.drinkwater

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sym.path.etic.drinkwater.databinding.ItemWaterOptionBinding

class WaterOptionsAdapter(
    private var options: List<WaterOption>,
    private val onOptionClick: (Int) -> Unit
) : RecyclerView.Adapter<WaterOptionsAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemWaterOptionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(option: WaterOption) {
            binding.tvAmount.text = "${option.amount}ML"
            binding.root.setOnClickListener {
                onOptionClick(option.amount)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWaterOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(options[position])
    }

    override fun getItemCount(): Int = options.size

    fun updateOptions(newOptions: List<WaterOption>) {
        options = newOptions
        notifyDataSetChanged()
    }
}