package com.example.zepay.ui.initial_balance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zepay.utils.DateUtils
import com.example.zepay.utils.FormatUtils
import com.example.zepay.utils.ValidationUtils
import com.example.zepay.viewmodel.StringViewModel
import java.util.Date

@Composable
fun AddInitialBalanceDialog(
    onDismiss: () -> Unit,
    onSave: (Double, Date) -> Unit
) {
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    var amountText by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf<String?>(null) }

    val currentDate = remember { Date() }
    val formattedDate = remember { DateUtils.formatInputDate(currentDate) }

    LaunchedEffect(amountText) {
        amountError = if (amountText.isNotBlank()) ValidationUtils.validateAmount(amountText).errorMessage else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.getAddInitialBalance()) },
        text = {
            Column {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.getAmount()) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = amountError != null,
                    singleLine = true
                )

                if (amountError != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = amountError!!, color = Color.Red, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${strings.getDate()}: $formattedDate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = FormatUtils.parseAmount(amountText)
                    if (amount != null && amount >= 0) {
                        onSave(amount, currentDate)
                        onDismiss()
                    }
                },
                enabled = amountError == null && amountText.isNotBlank()
            ) { Text(strings.getSave()) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(strings.getCancel()) } }
    )
}
