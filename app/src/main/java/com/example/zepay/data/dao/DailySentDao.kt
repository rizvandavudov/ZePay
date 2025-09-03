package com.example.zepay.data.dao



import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zepay.data.entities.DailySent
import kotlinx.coroutines.flow.Flow

@Dao // Room üçün Data Access Object
interface DailySentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sent: DailySent)

    @Delete
    suspend fun delete(sent: DailySent)

    @Query("SELECT * FROM daily_sent ORDER BY date DESC")
    fun getAllDailySent(): Flow<List<DailySent>>

    @Query("SELECT SUM(amount) FROM daily_sent")
    fun getTotalSentAmount(): Flow<Double?>

    @Query("SELECT * FROM daily_sent")
    suspend fun getAllOnce(): List<DailySent>

    @Query("DELETE FROM daily_sent")
    suspend fun clearAll()

    @Query("SELECT COALESCE(SUM(amount), 0) FROM daily_sent WHERE date BETWEEN :start AND :end")
    fun sumSentBetween(start: Long, end: Long): Flow<Double>


}


