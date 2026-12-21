package com.ailab.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailab.app.Screen
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.*

data class LabModule(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val screen: Screen
)

@Composable
fun DashboardScreen(
    store: AiMemoryStore,
    refreshKey: Int,
    onNavigate: (Screen) -> Unit,
    onReset: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    val totalPoints = remember(refreshKey) { store.totalPoints }
    val level = remember(refreshKey) { store.getAdaptationLevel() }
    val progress = remember(refreshKey) { store.getAdaptationProgress() }

    val modules = listOf(
        LabModule("Tebak Sandi", "Bobot Probabilitas", Icons.Default.Password, NeonCyan, Screen.PIN),
        LabModule("Batu-Gunting", "Markov Chain", Icons.Default.SportsEsports, SoftIndigo, Screen.RPS),
        LabModule("Tic-Tac-Toe", "Q-Learning 3x3", Icons.Default.GridOn, EmeraldReward, Screen.TICTACTOE),
        LabModule("Battleship", "Heatmap 6x6", Icons.Default.GpsFixed, AmberWarn, Screen.BATTLESHIP),
        LabModule("Pencil Balance", "Fisika 2D & RL", Icons.Default.Balance, NeonCyan, Screen.BALANCE)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("AI LAB", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, letterSpacing = 1.5.sp)
                Text("Laboratorium Pembelajaran Lokal", fontSize = 13.sp, color = TextMuted)
            }
            IconButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateSurface)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Reset Memori AI", tint = CrimsonAlert)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Kartu Ringkasan Total Poin AI
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(SlateSurface, Color(0xFF172554))))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TOTAL POIN AI", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonCyan, letterSpacing = 1.sp)
                    Surface(color = SoftIndigo.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                        Text(
                            "Level Adaptasi $level",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "$totalPoints PTS",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldReward
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldReward,
                    trackColor = SlateElevated
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "${(progress * 100).toInt()}% menuju level adaptasi berikutnya",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("MODE PERMAINAN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMuted, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(modules) { mod ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clickable { onNavigate(mod.screen) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(mod.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(mod.icon, contentDescription = null, tint = mod.accent)
                        }
                        Column {
                            Text(mod.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(mod.subtitle, fontSize = 12.sp, color = TextMuted)
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SlateSurface,
            title = { Text("Reset Memori AI?", color = TextPrimary) },
            text = { Text("Semua poin, Q-table, heatmap, dan pola belajar AI akan dihapus permanen.", color = TextMuted) },
            confirmButton = {
                TextButton(onClick = { onReset(); showResetDialog = false }) {
                    Text("Reset", color = CrimsonAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal", color = TextPrimary)
                }
            }
        )
    }
}
