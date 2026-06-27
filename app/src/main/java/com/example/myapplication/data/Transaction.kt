package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val description: String,
    val amount: Double,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String = "Other", // Food, Travel, Merchant, Bills, etc.
    val timestamp: Long = System.currentTimeMillis(),
    val isReminder: Boolean = false,
    val dueDate: Long? = null
)
