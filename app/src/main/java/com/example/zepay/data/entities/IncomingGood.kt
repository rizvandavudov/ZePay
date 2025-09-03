package com.example.zepay.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "incoming_goods",
    indices = [
        Index(value = ["date"]), // Date ilə axtarış üçün
        Index(value = ["amount"]), // Amount sorting üçün
        Index(value = ["date", "amount"]), // Combined queries üçün
    ]
)
data class IncomingGood(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val date: Date,
    val description: String? = null
)
