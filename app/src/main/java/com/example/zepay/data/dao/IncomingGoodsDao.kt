package com.example.zepay.data.dao


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zepay.data.entities.IncomingGood
import kotlinx.coroutines.flow.Flow

@Dao // Room DAO annotasiyası – bu interface Room-a əməliyyatları bildirir
interface IncomingGoodsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(good: IncomingGood)

    @Delete
    suspend fun delete(good: IncomingGood)

    @Query("SELECT * FROM incoming_goods ORDER BY date DESC")
    fun getAllIncomingGoods(): Flow<List<IncomingGood>>

    @Query("SELECT SUM(amount) FROM incoming_goods")
    fun getTotalIncomingAmount(): Flow<Double?>

    @Query("SELECT * FROM incoming_goods")
    suspend fun getAllOnce(): List<IncomingGood>

    @Query("DELETE FROM incoming_goods")
    suspend fun clearAll()

    @Query("SELECT COALESCE(SUM(amount), 0) FROM incoming_goods WHERE date BETWEEN :start AND :end")
    fun sumIncomingBetween(start: Long, end: Long): Flow<Double>



}
