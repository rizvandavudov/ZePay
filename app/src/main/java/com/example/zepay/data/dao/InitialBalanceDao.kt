package com.example.zepay.data.dao


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zepay.data.entities.InitialBalance
import kotlinx.coroutines.flow.Flow

@Dao // Room üçün DAO interfeysi
interface InitialBalanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(balance: InitialBalance)

    @Delete
    suspend fun delete(balance: InitialBalance)

    @Query("SELECT * FROM initial_balance ORDER BY date DESC")
    fun getAllInitialBalances(): Flow<List<InitialBalance>>

    @Query("SELECT SUM(amount) FROM initial_balance")
    fun getTotalInitialBalance(): Flow<Double?>

    @Query("SELECT * FROM initial_balance")
    suspend fun getAllOnce(): List<InitialBalance>

    @Query("DELETE FROM initial_balance")
    suspend fun clearAll()

}
