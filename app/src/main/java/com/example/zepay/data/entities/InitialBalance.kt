package com.example.zepay.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "initial_balance",
    indices = [
        Index(value = ["date"], unique = true) // Hər gün üçün yalnız bir initial balance
    ]
)
data class InitialBalance(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val date: Date
)