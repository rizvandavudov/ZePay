package com.example.zepay.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.zepay.data.dao.DailyExpenseDao
import com.example.zepay.data.dao.DailySentDao
import com.example.zepay.data.dao.DailyTakenDao
import com.example.zepay.data.dao.IncomingGoodsDao
import com.example.zepay.data.dao.InitialBalanceDao
import com.example.zepay.data.entities.DailyExpense
import com.example.zepay.data.entities.DailySent
import com.example.zepay.data.entities.DailyTaken
import com.example.zepay.data.entities.IncomingGood
import com.example.zepay.data.entities.InitialBalance

@Database(
    entities = [
        IncomingGood::class,
        DailyTaken::class,
        DailySent::class,
        DailyExpense::class,
        InitialBalance::class
    ],
    version = 2, // Version artırıldı
    exportSchema = true // Production üçün true etməliyik
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dailyExpenseDao(): DailyExpenseDao
    abstract fun dailySentDao(): DailySentDao
    abstract fun dailyTakenDao(): DailyTakenDao
    abstract fun incomingGoodsDao(): IncomingGoodsDao
    abstract fun initialBalanceDao(): InitialBalanceDao
}

// Migration strategy
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Index-lər əlavə etmək (Room avtomatik edir amma manual də edə bilərik)

        // IncomingGoods üçün index-lər
        database.execSQL("CREATE INDEX IF NOT EXISTS index_incoming_goods_date ON incoming_goods(date)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_incoming_goods_amount ON incoming_goods(amount)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_incoming_goods_date_amount ON incoming_goods(date, amount)")

        // DailyTaken üçün
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_taken_date ON daily_taken(date)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_taken_amount ON daily_taken(amount)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_taken_date_amount ON daily_taken(date, amount)")

        // DailySent üçün
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_sent_date ON daily_sent(date)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_sent_amount ON daily_sent(amount)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_sent_date_amount ON daily_sent(date, amount)")

        // DailyExpense üçün
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_expense_date ON daily_expense(date)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_expense_amount ON daily_expense(amount)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_expense_date_amount ON daily_expense(date, amount)")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_daily_expense_description ON daily_expense(description)")

        // InitialBalance üçün unique index
        database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_initial_balance_date ON initial_balance(date)")
    }
}