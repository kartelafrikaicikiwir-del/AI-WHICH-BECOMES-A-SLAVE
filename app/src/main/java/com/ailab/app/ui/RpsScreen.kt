package com.ailab.app.ui

import androidx.compose.foundation.background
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
import com.ailab.app.brains.RpsAiBrain
import com.ailab.app.brains.RpsMove
import com.ailab.app.brains.RpsRoundResult
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.*

@Composable
fun RpsScreen(store: AiMemoryStore, onBack: () -> Unit) {
    val brain = remember { RpsAiBrain(store) }
    var lastResult by remember { mutableStateOf<RpsRoundResult?>(null) }

    val total = (brain.aiWins + brain.userWins + brain.draws).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
            }
            Text("Batu-Gunting-Kertas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Skor Markov Chain", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
                    Box(modifier = Modifier.weight(brain.aiWins.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(EmeraldReward))
                    Box(modifier = Modifier.weight(brain.draws.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(AmberWarn))
                    Box(modifier = Modifier.weight(brain.userWins.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(CrimsonAlert))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("AI: ${brain.aiWins}", color = EmeraldReward, fontWeight = FontWeight.Bold)
                    Text("Seri: ${brain.draws}", color = AmberWarn, fontWeight = FontWeight.Bold)
                    Text("Kamu: ${brain.userWins}", color = CrimsonAlert, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        lastResult?.let { res ->
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${res.userMove.emoji}  vs  ${res.aiMove.emoji}", fontSize = 42.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    val statusText = when (res.outcome) {
                        "WIN" -> "AI Menang! (+${res.rewardEarned} PTS)"
                        "DRAW" -> "Seri (+${res.rewardEarned} PTS)"
                        else -> "Kamu Menang!"
                    }
                    val statusColor = when (res.outcome) {
                        "WIN" -> EmeraldReward
                        "DRAW" -> AmberWarn
                        else -> CrimsonAlert
                    }
                    Text(statusText, fontWeight = FontWeight.Bold, color = statusColor, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Keyakinan AI: ${(res.aiConfidence * 100).toInt()}%", color = NeonCyan, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text("Pilih langkahmu:", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RpsMove.entries.forEach { move ->
                Button(
                    onClick = { lastResult = brain.play(move) },
                    modifier = Modifier.weight(1f).height(76.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateSurface, contentColor = TextPrimary)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(move.emoji, fontSize = 24.sp)
                        Text(move.label, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
