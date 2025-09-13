package com.example.zepay.navigation

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.zepay.ui.HelpScreen.AboutScreen
import com.example.zepay.ui.ReportScreen.ReportScreen
import com.example.zepay.ui.backup.BackupScreen
import com.example.zepay.ui.daily_expense.DailyExpenseScreen
import com.example.zepay.ui.daily_sent.DailySentScreen
import com.example.zepay.ui.daily_taken.DailyTakenScreen
import com.example.zepay.ui.incoming_goods.IncomingGoodsScreen
import com.example.zepay.ui.main.MainScreen
import com.example.zepay.ui.splash.SplashScreen
import com.example.zepay.ui.support.SupportScreen

@Composable
fun ZePayNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Main.route) { MainScreen(navController) }
        composable(Screen.IncomingGoods.route) { IncomingGoodsScreen(navController) }
        composable(Screen.DailyTaken.route) { DailyTakenScreen(navController) }
        composable(Screen.DailySent.route) { DailySentScreen(navController) }
        composable(Screen.DailyExpense.route) { DailyExpenseScreen(navController) }
        composable(Screen.About.route) { AboutScreen(navController) }
        composable(Screen.Support.route) { SupportScreen(navController) }
        composable(Screen.Backup.route) {
            // Runtime API yoxlaması
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                BackupScreen(navController)
            } else {
                // Android 10-dan aşağı versiyalarda backup disabled
                AboutScreen(navController) // Yox başqa ekran
            }
        }
        composable(Screen.Report.route) { ReportScreen(navController) }
    }
}