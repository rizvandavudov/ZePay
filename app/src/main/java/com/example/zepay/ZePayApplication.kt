package com.example.zepay

import android.app.Application
import com.example.zepay.utils.StringManager
import com.example.zepay.utils.ValidationUtils
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ZePayApplication : Application() {

    @Inject
    lateinit var stringManager: StringManager

    override fun onCreate() {
        super.onCreate()
        // Initialize ValidationUtils with StringManager
        ValidationUtils.init(stringManager)
    }
}