package com.example.zepay.ui.main

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.zepay.R
import com.example.zepay.navigation.Screen
import com.example.zepay.ui.component.MainDrawer
import com.example.zepay.ui.initial_balance.AddInitialBalanceDialog
import com.example.zepay.viewmodel.MainViewModel
import com.example.zepay.viewmodel.StringViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MainScreen(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel()
) {
    // 🔤 i18n
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    val dateText = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Calendar.getInstance().time) }
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().time) }

    var showAddInitialDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val totalIncoming = viewModel.totalIncomingAmount.collectAsState().value
    val totalInitial = viewModel.totalInitialBalance.collectAsState().value
    val totalTaken   = viewModel.totalDailyTaken.collectAsState().value
    val totalExpense = viewModel.totalExpense.collectAsState().value
    val totalSent    = viewModel.totalDailySent.collectAsState().value
    val result = totalInitial + totalTaken - totalExpense - totalSent

    // DRAWER ANIMATION STATES
    var drawerOpen by remember { mutableStateOf(false) }
    val screenWidth = LocalDensity.current.run { LocalContext.current.resources.displayMetrics.widthPixels / density }
    val drawerWidth = screenWidth * 0.65f
    val animatedDrawerOffset by animateDpAsState(
        targetValue = if (drawerOpen) 0.dp else (-drawerWidth).dp,
        animationSpec = tween(durationMillis = 350)
    )

    // Eyni gecikmələr
    val delays = listOf(540,570,610,670,760,800,840,880,920,1040,1080,1120,1160,1200,1250)
    val anims = delays.map { delay ->
        Pair(
            animateDpAsState(targetValue = if (drawerOpen) 70.dp else 0.dp, animationSpec = tween(delay)),
            animateFloatAsState(targetValue = if (drawerOpen) 0f else 1f, animationSpec = tween(delay))
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
            .padding(horizontal = 3.dp, vertical = 15.dp)
    ) {
        // DRAWER
        Box(
            Modifier
                .fillMaxHeight()
                .width(drawerWidth.dp)
                .offset(x = animatedDrawerOffset)
                .shadow(8.dp)
        ) {
            MainDrawer(
                navController = navController,
                scope = rememberCoroutineScope(),
                closeDrawer = { drawerOpen = false },
                drawerOpen = drawerOpen,
                animationDelays = delays
            )
        }

        // MAIN CONTENT
        Box(
            Modifier
                .fillMaxSize()
                .offset(x = if (drawerOpen) drawerWidth.dp else 0.dp)
                .background(Color.White)
                .pointerInput(drawerOpen) {
                    if (drawerOpen) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (dragAmount < -18) { drawerOpen = false }
                        }
                    } else {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (dragAmount > 18) { drawerOpen = true }
                        }
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Yuxarı bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { drawerOpen = true },
                        modifier = Modifier
                            .offset(x = anims[0].first.value)
                            .alpha(anims[0].second.value)
                    ) {
                        // i18n contentDescription
                        Icon(Icons.Default.Menu, contentDescription = strings.getMainScreen())
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = strings.getAppDescription(),
                        modifier = Modifier
                            .height(55.dp)
                            .align(Alignment.CenterVertically)
                            .offset(x = anims[1].first.value)
                            .alpha(anims[1].second.value)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFC9E7FF)),
                            modifier = Modifier
                                .offset(x = anims[2].first.value)
                                .alpha(anims[2].second.value)
                        ) {
                            Text(
                                text = dateText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                fontSize = 15.sp,
                                color = Color(0xFF1565C0)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                            modifier = Modifier
                                .offset(x = anims[3].first.value)
                                .alpha(anims[3].second.value)
                        ) {
                            Text(
                                text = timeText,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp),
                                fontSize = 13.sp,
                                color = Color(0xFF1565C0)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Əməliyyatlar
                val actionLabels = listOf(
                    strings.getInitialBalance(),
                    strings.getIncomingGoods(),
                    strings.getDailyTaken(),
                    strings.getDailyExpense(),
                    strings.getDailySent()
                )
                val actionOnClicks = listOf<() -> Unit>(
                    { showAddInitialDialog = true },
                    { navController.navigate(Screen.IncomingGoods.route) },
                    { navController.navigate(Screen.DailyTaken.route) },
                    { navController.navigate(Screen.DailyExpense.route) },
                    { navController.navigate(Screen.DailySent.route) }
                )
                for (i in actionLabels.indices) {
                    Box(
                        modifier = Modifier
                            .offset(x = anims[4 + i].first.value)
                            .alpha(anims[4 + i].second.value)
                    ) {
                        ActionRow(
                            title = actionLabels[i],
                            onClick = actionOnClicks[i],
                            showMinus = (i == 0),
                            onMinusClick = { if (i == 0) showConfirmDialog = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Nəticə kartları (etiketlər i18n)
                val resultList = listOf(
                    strings.getIncomingGoods() to totalIncoming,
                    strings.getInitialBalance() to totalInitial,
                    strings.getDailyTaken() to totalTaken,
                    strings.getDailyExpense() to totalExpense,
                    strings.getDailySent() to totalSent
                )
                val moneyFmt = remember { NumberFormat.getNumberInstance(Locale.getDefault()) }
                for (i in resultList.indices) {
                    Box(
                        modifier = Modifier
                            .offset(x = anims[9 + i].first.value)
                            .alpha(anims[9 + i].second.value)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    resultList[i].first,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray
                                )
                                Text(
                                    "${moneyFmt.format(resultList[i].second)} ${strings.getCurrencySymbol()}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1565C0)
                                )
                            }
                        }
                    }
                }

                // Ümumi nəticə
                Box(
                    modifier = Modifier
                        .offset(x = anims[14].first.value)
                        .alpha(anims[14].second.value)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E88E5))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.getResult(), fontSize = 16.sp, color = Color.White)
                            Text(
                                "${moneyFmt.format(result)} ${strings.getCurrencySymbol()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Dialoglar — saxlanılıb, yalnız string-lər i18n edilib
                if (showAddInitialDialog) {
                    AddInitialBalanceDialog(
                        onDismiss = { showAddInitialDialog = false },
                        onSave = { amount, date ->
                            viewModel.insertInitialBalance(amount, date)
                            showAddInitialDialog = false
                        }
                    )
                }
                if (showConfirmDialog) {
                    AlertDialog(
                        onDismissRequest = { showConfirmDialog = false },
                        title = { Text(strings.getConfirm()) },
                        text  = { Text(strings.getTodayInitialDeleteConfirm()) }, // strings.xml: today_initial_delete_confirm
                        confirmButton = {
                            Button(onClick = {
                                viewModel.deleteTodayInitialBalance()
                                showConfirmDialog = false
                            }) { Text(strings.getYes()) }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { showConfirmDialog = false }) {
                                Text(strings.getNo())
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ActionRow(
    title: String,
    onClick: () -> Unit,
    showMinus: Boolean = false,
    onMinusClick: () -> Unit = {}
) {
    // 🔤 i18n
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Row {
            if (showMinus) {
                Button(
                    onClick = onMinusClick,
                    modifier = Modifier.padding(end = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text(strings.getDelete(), color = Color.White) }
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
            ) { Text(strings.getAdd().uppercase(Locale.getDefault()), color = Color.White) }
        }
    }
}
