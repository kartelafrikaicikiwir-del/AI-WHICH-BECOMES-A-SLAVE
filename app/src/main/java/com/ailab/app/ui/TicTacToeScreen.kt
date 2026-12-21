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
import com.ailab.app.brains.TicTacToeAiBrain
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.*

@Composable
fun TicTacToeScreen(store: AiMemoryStore, onBack: () -> Unit) {
    val brain = remember { TicTacToeAiBrain(store) }
    var board by remember { mutableStateOf(List(9) { "" }) }
    var status by remember { mutableStateOf("Giliran kamu (X)") }
    var gameOver by remember { mutableStateOf(false) }

    fun checkWinner(b: List<String>): String? {
        val lines = listOf(
            listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
            listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
            listOf(0,4,8), listOf(2,4,6)
        )
        for (l in lines) {
            if (b[l[0]].isNotEmpty() && b[l[0]] == b[l[1]] && b[l[1]] == b[l[2]]) return b[l[0]]
        }
        return if (b.none { it.isEmpty() }) "DRAW" else null
    }

    fun onCellClick(idx: Int) {
        if (gameOver || board[idx].isNotEmpty()) return
        val nextBoard = board.toMutableList()
        nextBoard[idx] = "X"
        board = nextBoard

        val w1 = checkWinner(nextBoard)
        if (w1 != null) {
            val pts = brain.finishGame(if (w1 == "DRAW") "DRAW" else "USER")
            status = if (w1 == "DRAW") "Seri! (+$pts PTS)" else "Kamu Menang! (+$pts PTS AI belajar)"
            gameOver = true
            return
        }

        val aiIdx = brain.chooseMove(nextBoard)
        if (aiIdx != -1) {
            nextBoard[aiIdx] = "O"
            board = nextBoard
        }

        val w2 = checkWinner(nextBoard)
        if (w2 != null) {
            val pts = brain.finishGame(if (w2 == "DRAW") "DRAW" else "AI")
            status = if (w2 == "DRAW") "Seri! (+$pts PTS)" else "AI Menang! (+$pts PTS)"
            gameOver = true
        }
    }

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
            Text("Tic-Tac-Toe Q-Learning", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("State Q-Table: ${brain.qTableSize()}", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("AI Menang: ${brain.aiWins}/${brain.gamesPlayed}", color = EmeraldReward, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(status, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val v = board[idx]
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SlateSurface)
                                .clickable { onCellClick(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = v,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (v == "X") SoftIndigo else NeonCyan
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = {
                board = List(9) { "" }
                status = "Giliran kamu (X)"
                gameOver = false
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SlateBg),
            modifier = Modifier.height(48.dp)
        ) {
            Text("Main Ulang", fontWeight = FontWeight.Bold)
        }
    }
}
