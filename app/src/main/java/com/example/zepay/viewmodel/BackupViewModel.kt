package com.example.zepay.viewmodel

import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zepay.repository.BackupRepository
import com.example.zepay.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class BackupStatus { Idle, Loading, Success, Error }

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository
) : ViewModel() {

    var status by mutableStateOf(BackupStatus.Idle)
        private set

    fun backup(
        context: Context,
        onDone: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        viewModelScope.launch {
            // Runtime API yoxlaması
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                onError(Exception("Backup funksiyası Android 10+ tələb edir"))
                return@launch
            }

            status = BackupStatus.Loading
            when (val result = backupRepository.backupData()) {
                is Result.Success -> {
                    status = BackupStatus.Success
                    onDone(result.data)
                    resetStatusLater()
                }
                is Result.Error -> {
                    status = BackupStatus.Error
                    onError(result.exception as? Exception ?: Exception(result.message))
                    resetStatusLater()
                }
                is Result.Loading -> {
                    // Already handled
                }
            }
        }
    }

    fun restore(
        file: File,
        onDone: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        viewModelScope.launch {
            // Runtime API yoxlaması
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                onError(Exception("Restore funksiyası Android 10+ tələb edir"))
                return@launch
            }

            status = BackupStatus.Loading
            when (val result = backupRepository.restoreData(file)) {
                is Result.Success -> {
                    status = BackupStatus.Success
                    onDone()
                    resetStatusLater()
                }
                is Result.Error -> {
                    status = BackupStatus.Error
                    onError(result.exception as? Exception ?: Exception(result.message))
                    resetStatusLater()
                }
                is Result.Loading -> {
                    // Already handled
                }
            }
        }
    }

    private fun resetStatusLater() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            status = BackupStatus.Idle
        }
    }
}