package com.example.zepay

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.zepay.navigation.ZePayNavGraph
import com.example.zepay.theme.ZePayTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZePayTheme {
                ZePayApp()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun ZePayApp() {
    val navController = rememberNavController()
    ZePayNavGraph(navController = navController)
}

