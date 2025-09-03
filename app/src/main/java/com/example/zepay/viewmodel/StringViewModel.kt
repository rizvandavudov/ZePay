package com.example.zepay.viewmodel

import com.example.zepay.utils.StringManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class StringViewModel @Inject constructor(
    private val stringManager: StringManager
) : BaseViewModel() {

    private val _strings = MutableStateFlow(stringManager)
    val strings: StateFlow<StringManager> = _strings.asStateFlow()
}