package com.example.zepay.data.dao



import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zepay.data.entities.DailyTaken
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyTakenDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(taken: DailyTaken)

    @Delete
    suspend fun delete(taken: DailyTaken)

    @Query("SELECT * FROM daily_taken ORDER BY date DESC")
    fun getAllDailyTaken(): Flow<List<DailyTaken>>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM daily_taken")
    fun getTotalTakenAmount(): Flow<Double>

    @Query("SELECT * FROM daily_taken")
    suspend fun getAllOnce(): List<DailyTaken>

    @Query("DELETE FROM daily_taken")
    suspend fun clearAll()

    @Query("SELECT COALESCE(SUM(amount), 0) FROM daily_taken WHERE date BETWEEN :start AND :end")
    fun sumTakenBetween(start: Long, end: Long): Flow<Double>


}