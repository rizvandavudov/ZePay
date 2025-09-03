package com.example.zepay.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Main : Screen("main")
    object IncomingGoods : Screen("incoming_goods")
    object DailyTaken : Screen("daily_taken")
    object DailySent : Screen("daily_sent")
    object DailyExpense : Screen("daily_expense")
    object About : Screen("AboutScreen")
    object Support : Screen("support")
    object Backup : Screen("backup_screen")
    object Report : Screen("report")
    object Settings : Screen("settings")
}
