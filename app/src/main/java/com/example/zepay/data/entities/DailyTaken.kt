package com.example.zepay.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "daily_taken",
    indices = [
        Index(value = ["date"]),
        Index(value = ["amount"]),
        Index(value = ["date", "amount"]),
    ]
)
data class DailyTaken(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val date: Date,
    val description: String? = null
)