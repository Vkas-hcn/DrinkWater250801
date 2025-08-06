package com.sym.path.etic.drinkwater

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sym.path.etic.drinkwater.databinding.WaterItemBinding
import java.text.SimpleDateFormat
import java.util.*

class WaterRecordsAdapter(
    private var records: List<WaterRecord>,
    private val dailyGoal: Int
) : RecyclerView.Adapter<WaterRecordsAdapter.ViewHolder>() {

    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
    private val parseFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    inner class ViewHolder(private val binding: WaterItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(record: WaterRecord, position: Int) {
            val time = Date(record.timestamp)
            binding.tvZzzcd.text = timeFormat.format(time)

            binding.tvCbbgrdfv.text = "${record.amount}ML"

            val progress = if (dailyGoal > 0) {
                (record.amount * 100 / dailyGoal.toFloat()).toInt().coerceAtMost(100)
            } else 0

            binding.spBgff.progress = progress

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            if (record.date == today) {
                binding.tvCdcdee.text = "Today"
            } else {
                try {
                    val date = parseFormat.parse(record.date)
                    date?.let {
                        binding.tvCdcdee.text = displayFormat.format(it)
                    }
                } catch (e: Exception) {
                    binding.tvCdcdee.text = record.date
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = WaterItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(records[position], position)
    }

    override fun getItemCount(): Int = records.size

    fun updateRecords(newRecords: List<WaterRecord>) {
        records = newRecords
        notifyDataSetChanged()
    }
}