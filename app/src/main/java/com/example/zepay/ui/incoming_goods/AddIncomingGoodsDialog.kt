package com.example.zepay.ui.incoming_goods

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
fun AddIncomingGoodsDialog(
    onDismiss: () -> Unit,
    onSave: (Double, Date, String) -> Unit
) {
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(DateUtils.formatInputDate(Date())) }

    var amountError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(amountText) {
        amountError = if (amountText.isNotBlank()) ValidationUtils.validateAmount(amountText).errorMessage else null
    }
    LaunchedEffect(description) {
        descriptionError = ValidationUtils.validateDescription(description).errorMessage
    }
    LaunchedEffect(dateText) {
        dateError = if (dateText.isNotBlank()) ValidationUtils.validateDate(dateText).errorMessage else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.getAddIncomingGood()) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.getAmount()) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = amountError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (amountError != null) {
                    Text(text = amountError!!, color = Color.Red, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.getDescription()) },
                    singleLine = false,
                    maxLines = 3,
                    isError = descriptionError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (descriptionError != null) {
                    Text(text = descriptionError!!, color = Color.Red, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("${strings.getDate()} (dd.MM.yyyy)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = dateError != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (dateError != null) {
                    Text(text = dateError!!, color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            val isFormValid = amountError == null && descriptionError == null && dateError == null
            Button(
                onClick = {
                    val validationResults = ValidationUtils.validateForm(amountText, description, dateText)
                    if (ValidationUtils.isFormValid(validationResults)) {
                        val amount = FormatUtils.parseAmount(amountText)!!
                        val date = DateUtils.parseInputDate(dateText)!!
                        onSave(amount, date, description.trim())
                    }
                },
                enabled = isFormValid && amountText.isNotBlank() && dateText.isNotBlank()
            ) { Text(strings.getSave()) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(strings.getCancel()) } }
    )
}
