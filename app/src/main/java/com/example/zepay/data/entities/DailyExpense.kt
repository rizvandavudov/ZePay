package com.example.zepay.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "daily_expense",
    indices = [
        Index(value = ["date"]),
        Index(value = ["amount"]),
        Index(value = ["date", "amount"]),
        Index(value = ["description"]) // Axtarış üçün description index
    ]
)
data class DailyExpense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val date: Date,
    val description: String? = null
)