package com.example.zepay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.zepay.navigation.ZePayNavGraph
import com.example.zepay.theme.ZePayTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZePayTheme {
                ZePayApp()
            }
        }
    }
}

@Composable
fun ZePayApp() {
    val navController = rememberNavController()
    ZePayNavGraph(navController = navController)
}