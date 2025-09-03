package com.example.zepay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    private val jobs = mutableListOf<Job>()

    protected fun launchJob(block: suspend CoroutineScope.() -> Unit): Job {
        val job = viewModelScope.launch(block = block)
        jobs.add(job)
        return job
    }

    protected fun <T> Flow<T>.asStateFlow(
        initialValue: T,
        started: SharingStarted = SharingStarted.WhileSubscribed(5000)
    ): StateFlow<T> {
        return this.stateIn(
            scope = viewModelScope,
            started = started,
            initialValue = initialValue
        )
    }

    override fun onCleared() {
        super.onCleared()
        // Cancel all jobs
        jobs.forEach { it.cancel() }
        jobs.clear()

        // Cancel viewModelScope (automatic but explicit for clarity)
        viewModelScope.cancel()
    }
}
