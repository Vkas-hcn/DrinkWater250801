package com.sym.path.etic.drinkwater


data class WaterRecord(
    val id: Long = System.currentTimeMillis(),
    val amount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String
)

data class DailyStats(
    val date: String,
    val totalAmount: Int,
    val goalAmount: Int,
    val records: List<WaterRecord>
)

data class WaterOption(
    val amount: Int
)