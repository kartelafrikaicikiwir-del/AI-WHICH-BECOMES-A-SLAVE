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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailab.app.brains.PinAiBrain
import com.ailab.app.brains.PinRoundResult
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.*

@Composable
fun PinScreen(store: AiMemoryStore, onBack: () -> Unit) {
    val brain = remember { PinAiBrain(store) }
    var inputPin by remember { mutableStateOf("") }
    var lastResult by remember { mutableStateOf<PinRoundResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
            }
            Text("Tebak Sandi / PIN", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Masukkan sandi (huruf & angka, maks 6):", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = inputPin,
                    onValueChange = { if (it.length <= 6) inputPin = it.uppercase().filter { c -> c.isLetterOrDigit() } },
                    singleLine = true,
                    placeholder = { Text("Contoh: A7B2") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (inputPin.isNotEmpty()) {
                            lastResult = brain.guessAndLearn(inputPin)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SlateBg)
                ) {
                    Text("Uji AI Sekarang", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        lastResult?.let { res ->
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Hasil Tebakan AI", fontWeight = FontWeight.Bold, color = NeonCyan)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sandi Kamu: ${res.secret}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Tebakan AI: ${res.guess}", color = SoftIndigo, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Cocok Posisi: ${res.exactMatches}  |  Cocok Karakter: ${res.charMatches}", color = TextMuted, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Keyakinan AI: ${(res.confidence * 100).toInt()}%  •  +${res.rewardEarned} PTS", color = EmeraldReward, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Prediksi Karakter Terkuat per Posisi", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (i in 0 until 6) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .background(SlateElevated, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("P${i + 1}", fontSize = 11.sp, color = TextMuted)
                            Text(brain.getTopHint(i), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total ronde belajar: ${brain.totalRounds}", fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}
