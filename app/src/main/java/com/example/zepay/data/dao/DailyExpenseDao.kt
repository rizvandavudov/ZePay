package com.example.zepay.data.dao



import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zepay.data.entities.DailyExpense
import kotlinx.coroutines.flow.Flow

@Dao // Room üçün DAO interfeysi
interface DailyExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: DailyExpense)

    @Delete
    suspend fun delete(expense: DailyExpense)

    @Query("SELECT * FROM daily_expense ORDER BY date DESC")
    fun getAllDailyExpenses(): Flow<List<DailyExpense>>

    @Query("SELECT SUM(amount) FROM daily_expense")
    fun getTotalExpenseAmount(): Flow<Double?>

    @Query("SELECT * FROM daily_expense")
    suspend fun getAllOnce(): List<DailyExpense>

    @Query("DELETE FROM daily_expense")
    suspend fun clearAll()

    @Query("SELECT COALESCE(SUM(amount), 0) FROM daily_expense WHERE date BETWEEN :start AND :end")
    fun sumExpenseBetween(start: Long, end: Long): Flow<Double>



}
