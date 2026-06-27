package com.example.myapplication.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>

    @Insert
    fun insertSync(transaction: Transaction)

    @Update
    fun updateSync(transaction: Transaction)

    @Delete
    fun deleteSync(transaction: Transaction)
    
    @Query("DELETE FROM transactions")
    fun deleteAllSync()

    @Insert
    suspend fun insert(transaction: Transaction)

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getTransactionsByTimeRange(startTime: Long): LiveData<List<Transaction>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'INCOME' AND timestamp >= :startTime")
    fun getIncomeByTimeRange(startTime: Long): LiveData<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND timestamp >= :startTime")
    fun getExpenseByTimeRange(startTime: Long): LiveData<Double?>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'EXPENSE' GROUP BY category")
    fun getExpenseByCategory(): LiveData<List<CategorySum>>
}

data class CategorySum(
    val category: String,
    val total: Double
)
