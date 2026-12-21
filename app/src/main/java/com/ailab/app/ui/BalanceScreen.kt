package com.ailab.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailab.app.brains.BalanceAiBrain
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*

@Composable
fun BalanceScreen(store: AiMemoryStore, onBack: () -> Unit) {
    val brain = remember { BalanceAiBrain(store) }

    var angle by remember { mutableFloatStateOf(0.05f) }      // radian
    var angVel by remember { mutableFloatStateOf(0f) }
    var cartX by remember { mutableFloatStateOf(0f) }         // -1f..1f
    var cartVel by remember { mutableFloatStateOf(0f) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var roundPts by remember { mutableIntStateOf(0) }
    var userImpulse by remember { mutableFloatStateOf(0f) }
    var isRunning by remember { mutableStateOf(true) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val dt = 0.016f // ~60 FPS
        val gravity = 9.8f
        val length = 1.15f
        var frameCounter = 0

        while (isRunning) {
            val state = brain.encodeState(angle, angVel, cartX)
            val action = brain.chooseAction(state) // -1, 0, 1
            val aiForce = action * 6.5f

            cartVel = (cartVel + (aiForce + userImpulse) * dt) * 0.90f
            userImpulse *= 0.6f
            cartX = (cartX + cartVel * dt * 0.35f).coerceIn(-0.85f, 0.85f)

            val angAcc = (gravity * sin(angle) - (aiForce * 0.38f) * cos(angle)) / length
            angVel = (angVel + angAcc * dt) * 0.985f
            angle += angVel * dt

            elapsedSec += dt
            frameCounter++

            val nextState = brain.encodeState(angle, angVel, cartX)
            val fell = abs(angle) > 1.05f

            if (fell) {
                brain.learn(state, action, -2.0, nextState)
                brain.saveEpisode(elapsedSec.toInt(), roundPts)
                // Reset episode otomatis untuk lanjut belajar
                angle = ((Math.random() - 0.5) * 0.12).toFloat()
                angVel = 0f
                cartX = 0f
                cartVel = 0f
                elapsedSec = 0f
                roundPts = 0
            } else {
                val reward = 1.0 - abs(angle)
                brain.learn(state, action, reward, nextState)
                if (frameCounter % 30 == 0) {
                    roundPts += 2
                }
            }
            delay(16L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
            }
            Text("Pencil Balance RL", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Waktu: ${elapsedSec.toInt()}s", color = NeonCyan, fontWeight = FontWeight.Bold)
                Text("Rekor: ${brain.bestStreakSec}s", color = EmeraldReward, fontWeight = FontWeight.Bold)
                Text("Episode: ${brain.episodes}", color = TextMuted, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SlateSurface)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        // Sentuhan jari user mengganggu keseimbangan
                        userImpulse += (dragAmount * 0.45f).coerceIn(-18f, 18f)
                        angVel += (dragAmount * 0.0045f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseY = size.height * 0.78f
                val centerX = size.width / 2f + (cartX * size.width * 0.35f)
                val pencilLen = size.height * 0.36f

                val tipX = centerX + sin(angle) * pencilLen
                val tipY = baseY - cos(angle) * pencilLen

                // Dasar meja
                drawLine(
                    color = SlateElevated,
                    start = Offset(30f, baseY),
                    end = Offset(size.width - 30f, baseY),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )

                // Pensil
                drawLine(
                    color = AmberWarn,
                    start = Offset(centerX, baseY),
                    end = Offset(tipX, tipY),
                    strokeWidth = 16f,
                    cap = StrokeCap.Round
                )

                // Piring di ujung pensil
                val plateHalf = 70f
                val px = cos(angle) * plateHalf
                val py = sin(angle) * plateHalf
                drawLine(
                    color = NeonCyan,
                    start = Offset(tipX - px, tipY - py),
                    end = Offset(tipX + px, tipY + py),
                    strokeWidth = 18f,
                    cap = StrokeCap.Round
                )
            }

            Text(
                "Geser kiri/kanan pada area untuk menyenggol piring!",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("State RL dipelajari: ${brain.qStateCount()}", color = SoftIndigo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("+$roundPts PTS ronde ini", color = EmeraldReward, fontWeight = FontWeight.Bold)
        }
    }
}
