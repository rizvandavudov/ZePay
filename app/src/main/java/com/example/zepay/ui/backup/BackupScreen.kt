package com.example.zepay.ui.backup

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.zepay.viewmodel.BackupStatus
import com.example.zepay.viewmodel.BackupViewModel
import com.example.zepay.viewmodel.StringViewModel
import java.io.File

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    navController: NavController,
    viewModel: BackupViewModel = hiltViewModel()
) {
    // i18n
    val stringsVm: StringViewModel = hiltViewModel()
    val strings by stringsVm.strings.collectAsState()

    var showButtons by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Fayl seçimi (RESTORE) — hardcoded mətnlər resurslara keçirildi
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    val tempFile = File(context.cacheDir, "restore.json")
                    inputStream?.use { stream ->
                        tempFile.outputStream().use { out -> stream.copyTo(out) }
                    }
                    viewModel.restore(
                        file = tempFile,
                        onDone = {
                            Toast.makeText(context, strings.getBackupSuccess(), Toast.LENGTH_LONG).show()
                        },
                        onError = { e ->
                            Toast.makeText(
                                context,
                                "${strings.getErrorGeneral()}: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    )
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "${strings.getErrorGeneral()}: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    )

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0D47A1), Color(0xFF1976D2))
                        )
                    )
                    .height(56.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = strings.getBack(),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.getBackupTitle(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E88E5), Color(0xFF0D47A1))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Text(
                    text = strings.getBackupTitle(),
                    fontSize = 22.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = strings.getBackupDescription(),
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = { showButtons = !showButtons },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(55.dp)
                ) {
                    Text(strings.getBackupStart(), fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(30.dp))

                AnimatedVisibility(visible = showButtons) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // BACKUP
                        Button(
                            onClick = {
                                viewModel.backup(
                                    context,
                                    onDone = { path ->
                                        Toast.makeText(
                                            context,
                                            "${strings.getBackupSuccess()}\n$path",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    },
                                    onError = { e ->
                                        Toast.makeText(
                                            context,
                                            "${strings.getErrorGeneral()}: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1565C0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(50.dp)
                        ) {
                            Icon(
                                Icons.Default.CloudUpload,
                                contentDescription = strings.getBackupCreate(),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.getBackupCreate(), color = Color.White)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // RESTORE
                        OutlinedButton(
                            onClick = { launcher.launch(arrayOf("application/json")) },
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder,
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(50.dp)
                        ) {
                            Icon(
                                Icons.Default.Restore,
                                contentDescription = strings.getBackupRestore()
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.getBackupRestore())
                        }
                    }
                }
            }

            // LOADING OVERLAY (mövcud məntiq saxlanılır, mesaj resursdan)
            AnimatedVisibility(
                visible = viewModel.status == BackupStatus.Loading,
                enter = fadeIn(animationSpec = tween(200)) + scaleIn(),
                exit = fadeOut(animationSpec = tween(200))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x99000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        Text(strings.getBackupLoading(), color = Color.White)
                    }
                }
            }
        }
    }
}
