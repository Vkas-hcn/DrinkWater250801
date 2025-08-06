package com.sym.path.etic.drinkwater

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.content.edit

class WaterRecordManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("water_records", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private const val KEY_WATER_RECORDS = "water_records"
        private const val KEY_WATER_OPTIONS = "water_options"
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val DEFAULT_GOAL = 2500
    }

    fun getAllRecords(): List<WaterRecord> {
        val json = prefs.getString(KEY_WATER_RECORDS, "[]")
        val type = object : TypeToken<List<WaterRecord>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveRecord(record: WaterRecord) {
        val records = getAllRecords().toMutableList()
        records.add(record)
        val json = gson.toJson(records)
        prefs.edit { putString(KEY_WATER_RECORDS, json) }
    }

    fun getTodayRecords(): List<WaterRecord> {
        val today = dateFormat.format(Date())
        return getAllRecords().filter { it.date == today }
    }

    fun getRecordsByDate(date: String): List<WaterRecord> {
        return getAllRecords().filter { it.date == date }
    }

    fun getTodayTotalAmount(): Int {
        return getTodayRecords().sumOf { it.amount }
    }

    fun getDailyGoal(): Int {
        return prefs.getInt(KEY_DAILY_GOAL, DEFAULT_GOAL)
    }

    fun setDailyGoal(goal: Int) {
        prefs.edit { putInt(KEY_DAILY_GOAL, goal) }
    }

    fun getTodayProgress(): Int {
        val total = getTodayTotalAmount()
        val goal = getDailyGoal()
        return if (goal > 0) (total * 100 / goal).coerceAtMost(100) else 0
    }

    fun getWaterOptions(): List<WaterOption> {
        val json = prefs.getString(KEY_WATER_OPTIONS, "[]")
        val type = object : TypeToken<List<WaterOption>>() {}.type
        val options = gson.fromJson<List<WaterOption>>(json, type) ?: emptyList()

        if (options.isEmpty()) {
            val defaultOptions = listOf(
                WaterOption(200),
                WaterOption(300),
                WaterOption(500)
            )
            saveWaterOptions(defaultOptions)
            return defaultOptions
        }
        return options
    }

    fun saveWaterOptions(options: List<WaterOption>) {
        val json = gson.toJson(options)
        prefs.edit().putString(KEY_WATER_OPTIONS, json).apply()
    }

    fun addWaterOption(amount: Int) {
        val options = getWaterOptions().toMutableList()
        if (!options.any { it.amount == amount }) {
            options.add(WaterOption(amount))
            saveWaterOptions(options)
        }
    }

    fun getAverageIntake(): Int {
        val records = getAllRecords()
        if (records.isEmpty()) return 0

        val dailyTotals = records.groupBy { it.date }
            .map { (_, dayRecords) -> dayRecords.sumOf { it.amount } }

        return if (dailyTotals.isNotEmpty()) dailyTotals.average().toInt() else 0
    }

    fun getDrinkingDays(): Int {
        return getAllRecords().map { it.date }.distinct().size
    }

    fun getAllDailyStats(): List<DailyStats> {
        val records = getAllRecords()
        return records.groupBy { it.date }
            .map { (date, dayRecords) ->
                DailyStats(
                    date = date,
                    totalAmount = dayRecords.sumOf { it.amount },
                    goalAmount = getDailyGoal(),
                    records = dayRecords.sortedBy { it.timestamp }
                )
            }
            .sortedByDescending { it.date }
    }
}