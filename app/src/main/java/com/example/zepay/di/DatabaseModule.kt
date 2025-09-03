package com.example.zepay.di

import android.content.Context
import androidx.room.Room
import com.example.zepay.data.AppDatabase
import com.example.zepay.data.MIGRATION_1_2
import com.example.zepay.data.dao.DailyExpenseDao
import com.example.zepay.data.dao.DailySentDao
import com.example.zepay.data.dao.DailyTakenDao
import com.example.zepay.data.dao.IncomingGoodsDao
import com.example.zepay.data.dao.InitialBalanceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(appContext, AppDatabase::class.java, "zepay_database")
            .addMigrations(MIGRATION_1_2) // Migration əlavə edildi
            // Development üçün fallback, production-da comment out et
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideDailyExpenseDao(db: AppDatabase): DailyExpenseDao = db.dailyExpenseDao()
    @Provides fun provideDailySentDao(db: AppDatabase): DailySentDao = db.dailySentDao()
    @Provides fun provideDailyTakenDao(db: AppDatabase): DailyTakenDao = db.dailyTakenDao()
    @Provides fun provideIncomingGoodsDao(db: AppDatabase): IncomingGoodsDao = db.incomingGoodsDao()
    @Provides fun provideInitialBalanceDao(db: AppDatabase): InitialBalanceDao = db.initialBalanceDao()
}