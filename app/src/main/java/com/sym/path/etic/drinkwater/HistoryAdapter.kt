package com.sym.path.etic.drinkwater

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sym.path.etic.drinkwater.databinding.HistoryItemDataBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(
    private var dailyStats: List<DailyStats>,
    private val onItemClick: (DailyStats) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
    private val parseFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    inner class ViewHolder(private val binding: HistoryItemDataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(stats: DailyStats) {
            val time = Date(stats.records.last().timestamp)
            binding.tvZzzcd.text = timeFormat.format(time)
            try {
                val date = parseFormat.parse(stats.date)
                date?.let {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                    binding.tvCdcdee.text = if (stats.date == today) "Today" else displayFormat.format(it)
                }
            } catch (e: Exception) {
                binding.tvCdcdee.text = stats.date
            }

            binding.tvCbbgrdfv.text = "${stats.totalAmount}ML"
            val cups = stats.records.size
            binding.tvCup.text = cups.toString()

            val progress = if (stats.goalAmount > 0) {
                (stats.totalAmount * 100 / stats.goalAmount.toFloat()).toInt().coerceAtMost(100)
            } else 0

            binding.spBgff.progress = progress


            binding.root.setOnClickListener {
                onItemClick(stats)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = HistoryItemDataBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(dailyStats[position])
    }

    override fun getItemCount(): Int = dailyStats.size

    fun updateStats(newStats: List<DailyStats>) {
        dailyStats = newStats
        notifyDataSetChanged()
    }
}