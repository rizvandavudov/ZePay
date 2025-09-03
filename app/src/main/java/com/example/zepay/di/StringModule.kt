package com.example.zepay.di

import android.content.Context
import com.example.zepay.utils.StringManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StringModule {

    @Provides
    @Singleton
    fun provideStringManager(@ApplicationContext context: Context): StringManager {
        return StringManager(context)
    }
}