package com.device.back.app.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.device.back.app.service.BackupService
import com.device.back.app.util.BackupPrefs
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val prefs = remember { BackupPrefs(context) }
    var running by remember { mutableStateOf(prefs.isBackupEnabled) }
    var total by remember { mutableStateOf(prefs.totalBackedUp) }
    var lastSync by remember { mutableStateOf(prefs.lastSyncTimeMillis) }

    AnimatedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Text("Device Back", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (running) "Backup service is active" else "Backup service is stopped",
                color = if (running) Color(0xFFB8F2D9) else Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    StatRow(label = "Items backed up", value = total.toString())
                    Spacer(modifier = Modifier.height(10.dp))
                    StatRow(
                        label = "Last sync",
                        value = if (lastSync == 0L) "Never" else
                            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(lastSync))
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (running) {
                        prefs.isBackupEnabled = false
                        context.stopService(Intent(context, BackupService::class.java))
                    } else {
                        prefs.isBackupEnabled = true
                        val intent = Intent(context, BackupService::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(intent)
                        } else {
                            context.startService(intent)
                        }
                    }
                    running = !running
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (running) Color(0xFFFF8A80) else Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(if (running) AppIcons.Stop else AppIcons.Start, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.height(0.dp))
                Text(
                    text = if (running) "  Stop backup" else "  Start backup",
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "New photos & videos are uploaded automatically to your Telegram " +
                    "channel while this is running. You can stop it anytime.",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
