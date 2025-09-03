// ui/incoming_goods/IncomingGoodsScreen.kt - UPDATED (i18n + error/empty/loading)
package com.example.zepay.ui.incoming_goods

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.MaterialTheme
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
import com.example.zepay.data.entities.IncomingGood
import com.example.zepay.ui.components.ErrorMessage
import com.example.zepay.ui.components.ItemKeys
import com.example.zepay.ui.components.LoadingOverlay
import com.example.zepay.ui.components.MessageType
import com.example.zepay.ui.components.OptimizedLazyColumn
import com.example.zepay.ui.components.rememberSearchFilter
import com.example.zepay.utils.FormatUtils
import com.example.zepay.viewmodel.IncomingGoodsViewModel
import com.example.zepay.viewmodel.StringViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun IncomingGoodsScreen(navController: NavHostController) {
    val viewModel: IncomingGoodsViewModel = hiltViewModel()

    // 🔤 Strings (i18n)
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    val goods by viewModel.incomingGoods.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorState by viewModel.errorState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<IncomingGood?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val totalAmount = goods.sumOf { it.amount }

    // Optimized search filtering
    val filteredList = rememberSearchFilter(
        items = goods,
        query = searchQuery
    ) { item ->
        listOf(
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(item.date),
            item.amount.toString(),
            item.description.orEmpty()
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E88E5), Color(0xFF0D47A1))))
            .padding(horizontal = 10.dp, vertical = 30.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header: Back + Search + Add
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                val backComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.back_out)
                )
                val backProgress by animateLottieCompositionAsState(
                    backComposition,
                    iterations = LottieConstants.IterateForever
                )
                IconButton(onClick = { navController.popBackStack() }) {
                    LottieAnimation(
                        composition = backComposition,
                        progress = { backProgress },
                        modifier = Modifier.size(48.dp)
                    )
                }

                // Search pill (i18n)
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(30.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = strings.getSearch(),
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            decorationBox = { inner ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = strings.getSearchPlaceholder(),
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 14.sp
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Add button
                val addComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.add_new)
                )
                val addProgress by animateLottieCompositionAsState(
                    addComposition,
                    iterations = LottieConstants.IterateForever
                )
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .width(60.dp)
                ) {
                    LottieAnimation(
                        composition = addComposition,
                        progress = { addProgress },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // LIST + i18n empty/error/loading
            OptimizedLazyColumn(
                items = filteredList,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 110.dp),
                isLoading = isLoading && goods.isEmpty(),
                error = errorState,
                emptyMessage = strings.getEmptyList(),
                itemKey = { item -> ItemKeys.forIncomingGood(item) }
            ) { item ->
                IncomingGoodItem(
                    item = item,
                    onDeleteClick = { itemToDelete = item }
                )
            }
        }

        // Bottom total overlay (i18n label + currency utils)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFF1E88E5).copy(alpha = 0.70f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(vertical = 20.dp, horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.getTotalAmount(),
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = FormatUtils.formatCurrencyFlexible(totalAmount),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ERROR MESSAGE OVERLAY (i18n dismiss handled in VM)
        ErrorMessage(
            message = errorState,
            messageType = MessageType.ERROR,
            isVisible = errorState != null,
            onDismiss = { viewModel.clearError() },
            modifier = Modifier.align(Alignment.TopCenter),
            autoDismissAfter = 5000L
        )

        // LOADING OVERLAY (i18n)
        LoadingOverlay(
            isLoading = isLoading,
            message = strings.getLoadingData()
        )
    }

    // Add Dialog
    if (showAddDialog) {
        AddIncomingGoodsDialog(
            onDismiss = { showAddDialog = false },
            onSave = { amount, date, description ->
                viewModel.insert(
                    IncomingGood(amount = amount, date = date, description = description)
                )
                showAddDialog = false
            }
        )
    }

    // Delete confirmation (i18n)
    itemToDelete?.let { item ->
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text(strings.getConfirmDelete()) },
            text = {
                Text(
                    "${strings.getDate()}: ${dateFormat.format(item.date)}\n" +
                            "${strings.getAmount()}: ${FormatUtils.formatAmountFlexible(item.amount)}\n\n" +
                            strings.getConfirmDeleteMessage()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.delete(item)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.getYes(), color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { itemToDelete = null }) {
                    Text(strings.getNo())
                }
            }
        )
    }
}

@Composable
fun IncomingGoodItem(
    item: IncomingGood,
    onDeleteClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val delComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.delete_animation)
    )
    val delProgress by animateLottieCompositionAsState(
        delComposition,
        iterations = LottieConstants.IterateForever
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(57.dp)
            .padding(vertical = 3.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 5.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date pill
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF43A047), Color(0xFF6AD86E))
                            ),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = dateFormat.format(item.date),
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }

                Column {
                    Text(
                        text = FormatUtils.formatCurrencyFlexible(item.amount),
                        color = Color(0xFF071952),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                    if (!item.description.isNullOrBlank()) {
                        Text(
                            text = item.description!!,
                            color = Color(0xFF000000).copy(alpha = 0.55f),
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            IconButton(onClick = onDeleteClick) {
                LottieAnimation(
                    composition = delComposition,
                    progress = { delProgress },
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}
