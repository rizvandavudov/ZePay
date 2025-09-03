package com.example.zepay.ui.component

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.zepay.R
import com.example.zepay.viewmodel.StringViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

data class DrawerMenuItem(val title: String, val icon: ImageVector, val route: String)

@Composable
fun MainDrawer(
    navController: NavController,
    scope: CoroutineScope,
    closeDrawer: suspend () -> Unit,
    selectedRoute: String = "main",
    drawerOpen: Boolean = true,
    animationDelays: List<Int> = emptyList()
) {
    // Strings (i18n)
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    var userName by remember { mutableStateOf("İstifadəçi") }
    var showEditDialog by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf("") }
    var profileImagePath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        userName = prefs.getString("user_name", userName) ?: userName
        profileImagePath = prefs.getString("profile_image_path", null)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val imagePath = saveImageToInternalStorage(context, it)
            if (imagePath != null) {
                prefs.edit().putString("profile_image_path", imagePath).apply()
                profileImagePath = imagePath
            }
        }
    }

    val menuItems = listOf(
        DrawerMenuItem(strings.getIncomingGoods(), Icons.Filled.Inventory, "incoming_goods"),
        DrawerMenuItem(strings.getDailyTaken(), Icons.Filled.AttachMoney, "daily_taken"),
        DrawerMenuItem(strings.getDailyExpense(), Icons.AutoMirrored.Filled.ReceiptLong, "daily_expense"),
        DrawerMenuItem(strings.getDailySent(), Icons.AutoMirrored.Filled.Send, "daily_sent"),
        DrawerMenuItem(strings.getReportScreen(), Icons.Filled.PieChart, "report"),
        DrawerMenuItem(strings.getAboutScreen(), Icons.Filled.Info, "AboutScreen"),
        DrawerMenuItem(strings.getSupportScreen(), Icons.Filled.SupportAgent, "support"),
        DrawerMenuItem(strings.getBackupScreen(), Icons.Filled.Backup, "backup_screen"),
    )

    // MainScreen ilə eyni delays
    val delays = if (animationDelays.isNotEmpty()) animationDelays else listOf(
        540, 570, 610, 670, 760, 800, 840, 880, 920, 1040, 1080, 1120, 1160, 1200, 1250
    )
    delays.map { delay ->
        Pair(
            animateDpAsState(
                targetValue = if (drawerOpen) 60.dp else 0.dp,
                animationSpec = tween(durationMillis = delay)
            ),
            animateFloatAsState(
                targetValue = if (drawerOpen) 1f else 0f,
                animationSpec = tween(durationMillis = delay)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(260.dp)
            .background(Color(0xFF181F2D))
            .padding(start = 24.dp, end = 16.dp, top = 44.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Profil şəkli
        val bitmap = profileImagePath?.let { BitmapFactory.decodeFile(it) }
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0xFF232E42))
                .border(2.dp, Color(0xFF2176FF), CircleShape)
                .clickable { launcher.launch("image/*") }
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.profil),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(13.dp))

        // Ad
        Text(
            userName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable {
                    tempName = userName
                    showEditDialog = true
                }
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Menyu itemləri
        menuItems.forEach { item ->
            DrawerItemModern(
                title = item.title,
                icon = item.icon,
                selected = selectedRoute == item.route,
                onClick = {
                    navController.navigate(item.route)
                    scope.launch { closeDrawer() }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            strings.getAppVersion(), // məsələn: "Versiya 1.0.0"
            color = Color(0x668899aa),
            fontSize = 13.sp,
            modifier = Modifier
                .padding(bottom = 12.dp)
                .align(Alignment.Start)
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(strings.getSupportQuestion()) }, // İstəsən ayrıca "edit_name_title" string açarı əlavə edə bilərik
            text = {
                TextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    userName = tempName.ifBlank { userName }
                    prefs.edit().putString("user_name", userName).apply()
                    showEditDialog = false
                }) { Text(strings.getSave()) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditDialog = false }) { Text(strings.getCancel()) }
            }
        )
    }
}

@Composable
fun DrawerItemModern(title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(if (selected) Color(0xFF2176FF).copy(alpha = 0.16f) else Color.Transparent, label = "")
    val iconColor by animateColorAsState(if (selected) Color(0xFF2176FF) else Color(0xFFB0B6C6), label = "")
    val textColor by animateColorAsState(if (selected) Color(0xFF2176FF) else Color(0xFFE4E8EF), label = "")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(start = 4.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(23.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, fontSize = 16.sp, color = textColor, fontWeight = FontWeight.Medium)
    }
}

// Util
fun saveImageToInternalStorage(context: Context, imageUri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(imageUri)
        val file = File(context.filesDir, "profile_image.jpg")
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
