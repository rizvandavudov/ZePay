package com.example.zepay.ui.ReportScreen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.zepay.viewmodel.ReportViewModel
import com.example.zepay.viewmodel.StringViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(navController: NavHostController) {
    val vm: ReportViewModel = hiltViewModel()
    val state by vm.uiState.collectAsState()

    // 🔤 i18n
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    val df = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val money = remember { NumberFormat.getNumberInstance(Locale.getDefault()) }

    val bgTop = Color(0xFF1E88E5)
    val bgBottom = Color(0xFF0D47A1)

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    if (showStartPicker) {
        val startPickerState = rememberDatePickerState(initialSelectedDateMillis = state.startDate.time)
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    startPickerState.selectedDateMillis?.let { vm.setStart(Date(it)) }
                    showStartPicker = false
                }) { Text(strings.getReportSelect()) }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text(strings.getReportCancel()) } }
        ) { DatePicker(state = startPickerState) }
    }

    if (showEndPicker) {
        val endPickerState = rememberDatePickerState(initialSelectedDateMillis = state.endDate.time)
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    endPickerState.selectedDateMillis?.let { vm.setEnd(Date(it)) }
                    showEndPicker = false
                }) { Text(strings.getReportSelect()) }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text(strings.getReportCancel()) } }
        ) { DatePicker(state = endPickerState) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(strings.getReportTitle(), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.getBack())
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .padding(inner)
                .padding(16.dp)
        ) {
            // Tarix filtr düymələri
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    AssistChip(
                        onClick = { showStartPicker = true },
                        label = { Text(strings.getReportStartDate(df.format(state.startDate)), fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, null, Modifier.size(16.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White,
                            labelColor = Color(0xFF071952),
                            leadingIconContentColor = Color(0xFF071952)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(32.dp).width(175.dp)
                    )
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    AssistChip(
                        onClick = { showEndPicker = true },
                        label = { Text(strings.getReportEndDate(df.format(state.endDate)), fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, null, Modifier.size(16.dp)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White,
                            labelColor = Color(0xFF071952),
                            leadingIconContentColor = Color(0xFF071952)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(32.dp).width(175.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // 2x2 kartlar
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ReportStatCard(strings.getReportIncomingAmount(), "${money.format(state.incomingSum)} ${strings.getCurrencySymbol()}", Modifier.weight(1f))
                ReportStatCard(strings.getReportTakenAmount(),    "${money.format(state.takenSum)} ${strings.getCurrencySymbol()}",    Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ReportStatCard(strings.getReportExpenseAmount(), "${money.format(state.expenseSum)} ${strings.getCurrencySymbol()}", Modifier.weight(1f))
                ReportStatCard(strings.getReportSentAmount(),    "${money.format(state.sentSum)} ${strings.getCurrencySymbol()}",    Modifier.weight(1f))
            }

            Spacer(Modifier.height(30.dp))

            Text(
                text = strings.getReportFinancialDistribution(),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            DonutChart(
                values = listOf(state.incomingSum, state.takenSum, state.expenseSum, state.sentSum),
                labels = listOf(
                    strings.getReportLegendIncoming(),
                    strings.getReportLegendTaken(),
                    strings.getReportLegendExpense(),
                    strings.getReportLegendSent()
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(Modifier.height(40.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E88E5).copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.getReportTotalBalance(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                val bal = state.balance
                Text("${money.format(bal)} ${strings.getCurrencySymbol()}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun ReportStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(1.dp)
                .fillMaxWidth()
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = Color(0xFF5F6B7A), fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Color(0xFF071952), fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
    }
}

@Composable
private fun DonutChart(values: List<Double>, labels: List<String>, modifier: Modifier = Modifier) {
    val total = values.sum().coerceAtLeast(0.00001)
    val angles = values.map { 360f * (it / total).toFloat() }
    val legendColors = listOf(
        Color(0xFF42A5F5), // Gələn mal
        Color(0xFF26A69A), // Götürülən
        Color(0xFFEF5350), // Xərclər
        Color(0xFFFFB74D)  // Göndərilən
    )

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(160.dp)) {
            var start = -90f
            angles.forEachIndexed { i, sweep ->
                drawArc(
                    color = legendColors[i % legendColors.size],
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = size.minDimension * 0.12f)
                )
                start += sweep
            }
        }

        Spacer(Modifier.height(25.dp))

        // Legend
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                labels.forEachIndexed { i, label ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(10.dp)
                                .background(legendColors[i], RoundedCornerShape(2.dp))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(label, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
