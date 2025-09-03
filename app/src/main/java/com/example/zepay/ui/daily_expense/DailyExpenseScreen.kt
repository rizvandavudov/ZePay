package com.example.zepay.ui.daily_expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.zepay.R
import com.example.zepay.data.entities.DailyExpense
import com.example.zepay.ui.components.ItemKeys
import com.example.zepay.ui.components.OptimizedLazyColumn
import com.example.zepay.ui.components.ScreenWithErrorHandling
import com.example.zepay.ui.components.rememberSearchFilter
import com.example.zepay.utils.FormatUtils
import com.example.zepay.viewmodel.DailyExpenseViewModel
import com.example.zepay.viewmodel.StringViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DailyExpenseScreen(navController: NavHostController) {
    val viewModel: DailyExpenseViewModel = hiltViewModel()

    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    val expenseList by viewModel.dailyExpenseList.collectAsState()
    val errorState by viewModel.errorState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<DailyExpense?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = rememberSearchFilter(items = expenseList, query = searchQuery) { item ->
        listOf(
            item.amount.toString(),
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(item.date),
            item.description.orEmpty()
        )
    }

    val totalAmount = expenseList.sumOf { it.amount }

    ScreenWithErrorHandling(
        isLoading = isLoading,
        error = errorState,
        onErrorDismiss = { viewModel.clearError() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1E88E5), Color(0xFF0D47A1))))
                .padding(horizontal = 10.dp, vertical = 30.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val backComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.back_out))
                    val backProgress by animateLottieCompositionAsState(backComposition, iterations = LottieConstants.IterateForever)
                    IconButton(onClick = { navController.popBackStack() }) {
                        LottieAnimation(composition = backComposition, progress = { backProgress }, modifier = Modifier.size(48.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(220.dp).height(30.dp)
                            .background(Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, contentDescription = strings.getSearch(), tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty())
                                        Text(strings.getSearchPlaceholder(), color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.add_new))
                    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
                    Button(
                        onClick = { showDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(48.dp).width(60.dp)
                    ) { LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.fillMaxSize()) }
                }

                Spacer(modifier = Modifier.height(5.dp))

                OptimizedLazyColumn(
                    items = filteredList,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 110.dp),
                    isLoading = isLoading,
                    error = null,
                    emptyMessage = strings.getEmptyList(),
                    itemKey = { ItemKeys.forDailyExpense(it) }
                ) { item ->
                    DailyExpenseItem(item = item, onDelete = { itemToDelete = item })
                }
            }

            Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E88E5).copy(alpha = 0.70f), shape = RoundedCornerShape(18.dp))
                        .padding(vertical = 20.dp, horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.getTotalAmount(), color = Color.White.copy(alpha = 0.9f), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    Text(FormatUtils.formatCurrencyFlexible(totalAmount), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDialog) {
        AddDailyExpenseDialog(
            onDismiss = { showDialog = false },
            onSave = { amount, date, description ->
                viewModel.insert(DailyExpense(amount = amount, date = date, description = description.ifBlank { null }))
                showDialog = false
            }
        )
    }

    itemToDelete?.let { item ->
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text(strings.getConfirmDelete()) },
            text = {
                Text("${strings.getDate()}: ${dateFormat.format(item.date)}\n" +
                        "${strings.getAmount()}: ${FormatUtils.formatAmountFlexible(item.amount)}\n\n" +
                        strings.getConfirmDeleteMessage())
            },
            confirmButton = {
                Button(onClick = { viewModel.delete(item); itemToDelete = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) {
                    Text(strings.getYes(), color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { itemToDelete = null }) { Text(strings.getNo()) }
            }
        )
    }
}

@Composable
fun DailyExpenseItem(item: DailyExpense, onDelete: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.delete_animation))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    Card(
        modifier = Modifier.fillMaxWidth().height(60.dp).padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(brush = Brush.horizontalGradient(listOf(Color(0xFF43A047), Color(0xFF6AD86E))), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) { Text(dateFormat.format(item.date), color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp) }

                Column {
                    Text(FormatUtils.formatCurrencyFlexible(item.amount), color = Color(0xFF071952), fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    if (!item.description.isNullOrBlank()) {
                        Text(item.description!!, color = Color(0xFF000000).copy(alpha = 0.55f), fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
            IconButton(onClick = onDelete) { LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.size(40.dp)) }
        }
    }
}
