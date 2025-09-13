package com.example.zepay.repository

import android.content.Context
import android.os.Build
import android.os.Environment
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
import com.example.zepay.utils.Result
import com.example.zepay.utils.safeRepositoryCall
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileWriter
import javax.inject.Inject
import javax.inject.Singleton

data class BackupData(
    val incomingGoods: List<IncomingGood>,
    val dailyTaken: List<DailyTaken>,
    val dailySent: List<DailySent>,
    val dailyExpenses: List<DailyExpense>,
    val initialBalances: List<InitialBalance>,
    val backupDate: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0"
)

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val incomingGoodsDao: IncomingGoodsDao,
    private val dailyTakenDao: DailyTakenDao,
    private val dailySentDao: DailySentDao,
    private val dailyExpenseDao: DailyExpenseDao,
    private val initialBalanceDao: InitialBalanceDao
) {
    private val gson = Gson()

    suspend fun backupData(): Result<String> {
        return safeRepositoryCall(
            operation = {
                // API level yoxlaması
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    throw IllegalStateException("Backup funksiyası Android 10+ tələb edir")
                }

                val backupData = BackupData(
                    incomingGoods = incomingGoodsDao.getAllOnce(),
                    dailyTaken = dailyTakenDao.getAllOnce(),
                    dailySent = dailySentDao.getAllOnce(),
                    dailyExpenses = dailyExpenseDao.getAllOnce(),
                    initialBalances = initialBalanceDao.getAllOnce()
                )

                val jsonString = gson.toJson(backupData)
                val fileName = "zepay_backup_${System.currentTimeMillis()}.json"

                // Android 10+ üçün scoped storage
                val downloadsDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                } else {
                    // Android 10-dan aşağı için fallback
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                }

                if (downloadsDir != null && !downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }

                val backupFile = File(downloadsDir, fileName)
                FileWriter(backupFile).use { writer ->
                    writer.write(jsonString)
                }

                backupFile.absolutePath
            },
            errorContext = "Backup Data"
        )
    }

    suspend fun restoreData(file: File): Result<Unit> {
        return safeRepositoryCall(
            operation = {
                if (!file.exists()) {
                    throw IllegalArgumentException("Backup faylı tapılmadı")
                }

                val jsonString = file.readText()
                val type = object : TypeToken<BackupData>() {}.type
                val backupData: BackupData = gson.fromJson(jsonString, type)

                // Validation
                if (backupData.backupDate <= 0) {
                    throw IllegalArgumentException("Etibarsız backup data")
                }

                // Clear existing data
                incomingGoodsDao.clearAll()
                dailyTakenDao.clearAll()
                dailySentDao.clearAll()
                dailyExpenseDao.clearAll()
                initialBalanceDao.clearAll()

                // Restore data
                backupData.incomingGoods.forEach { incomingGoodsDao.insert(it) }
                backupData.dailyTaken.forEach { dailyTakenDao.insert(it) }
                backupData.dailySent.forEach { dailySentDao.insert(it) }
                backupData.dailyExpenses.forEach { dailyExpenseDao.insert(it) }
                backupData.initialBalances.forEach { initialBalanceDao.insert(it) }
            },
            errorContext = "Restore Data"
        )
    }
}