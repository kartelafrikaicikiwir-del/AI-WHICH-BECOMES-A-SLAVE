package com.ailab.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailab.app.brains.BattleshipAiBrain
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.*

@Composable
fun BattleshipScreen(store: AiMemoryStore, onBack: () -> Unit) {
    val size = 6
    val brain = remember { BattleshipAiBrain(store, size) }
    var phase by remember { mutableStateOf("SETUP") } // SETUP, PLAY, DONE
    var userShips by remember { mutableStateOf(setOf<Pair<Int, Int>>()) }
    var aiShots by remember { mutableStateOf(Array(size) { IntArray(size) }) } // 0=empty, 1=miss, 2=hit
    var status by remember { mutableStateOf("Pilih 4 sel untuk menaruh kapalmu") }
    var hitsCount by remember { mutableIntStateOf(0) }
    var shotsCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
            }
            Text("Battleship 6x6", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(status, color = NeonCyan, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until size) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until size) {
                        val isShip = (r to c) in userShips
                        val shotState = aiShots[r][c]
                        val heat = brain.heatmap[r][c]
                        val bg = when {
                            shotState == 2 -> CrimsonAlert
                            shotState == 1 -> SlateElevated
                            isShip -> SoftIndigo
                            heat > 0 -> NeonCyan.copy(alpha = (0.12f + heat * 0.08f).coerceAtMost(0.55f))
                            else -> SlateSurface
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .clickable(enabled = phase == "SETUP") {
                                    userShips = if (isShip) {
                                        userShips - (r to c)
                                    } else if (userShips.size < 4) {
                                        userShips + (r to c)
                                    } else userShips
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    shotState == 2 -> "X"
                                    shotState == 1 -> "•"
                                    isShip -> "S"
                                    heat > 0 -> "$heat"
                                    else -> ""
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (phase) {
            "SETUP" -> Button(
                onClick = {
                    if (userShips.size == 4) {
                        brain.saveUserShipLayout(userShips)
                        brain.resetRound()
                        phase = "PLAY"
                        status = "Ketuk 'AI Tembak' untuk melihat AI berburu!"
                    }
                },
                enabled = userShips.size == 4,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SlateBg)
            ) {
                Text("Mulai (${userShips.size}/4 kapal)", fontWeight = FontWeight.Bold)
            }
            "PLAY" -> Button(
                onClick = {
                    val (r, c) = brain.chooseShot(aiShots)
                    val copy = Array(size) { aiShots[it].clone() }
                    val hit = (r to c) in userShips
                    copy[r][c] = if (hit) 2 else 1
                    aiShots = copy
                    shotsCount++
                    brain.recordOutcome(r, c, hit)
                    if (hit) {
                        hitsCount++
                        status = "KENA di (${r + 1},${c + 1})! +10 PTS"
                        if (hitsCount == 4) {
                            phase = "DONE"
                            status = "AI menghancurkan semua kapal dalam $shotsCount tembakan!"
                        }
                    } else {
                        status = "Meliset di (${r + 1},${c + 1})"
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldReward, contentColor = SlateBg)
            ) {
                Text("AI Tembak ($shotsCount)", fontWeight = FontWeight.Bold)
            }
            "DONE" -> Button(
                onClick = {
                    userShips = emptySet()
                    aiShots = Array(size) { IntArray(size) }
                    hitsCount = 0
                    shotsCount = 0
                    phase = "SETUP"
                    status = "Pilih 4 sel lagi (heatmap diperbarui!)"
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SlateBg)
            ) {
                Text("Ronde Baru", fontWeight = FontWeight.Bold)
            }
        }
    }
}
