package com.ailab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.ailab.app.data.AiMemoryStore
import com.ailab.app.theme.AiLabTheme
import com.ailab.app.theme.SlateBg
import com.ailab.app.ui.*

enum class Screen {
    DASHBOARD, PIN, RPS, TICTACTOE, BATTLESHIP, BALANCE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = AiMemoryStore(applicationContext)

        setContent {
            AiLabTheme {
                var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }
                var refreshKey by remember { mutableIntStateOf(0) }

                Surface(modifier = Modifier.fillMaxSize(), color = SlateBg) {
                    Crossfade(targetState = currentScreen, label = "screen_nav") { screen ->
                        when (screen) {
                            Screen.DASHBOARD -> DashboardScreen(
                                store = store,
                                refreshKey = refreshKey,
                                onNavigate = { currentScreen = it },
                                onReset = {
                                    store.resetAll()
                                    refreshKey++
                                }
                            )
                            Screen.PIN -> PinScreen(store = store, onBack = { refreshKey++; currentScreen = Screen.DASHBOARD })
                            Screen.RPS -> RpsScreen(store = store, onBack = { refreshKey++; currentScreen = Screen.DASHBOARD })
                            Screen.TICTACTOE -> TicTacToeScreen(store = store, onBack = { refreshKey++; currentScreen = Screen.DASHBOARD })
                            Screen.BATTLESHIP -> BattleshipScreen(store = store, onBack = { refreshKey++; currentScreen = Screen.DASHBOARD })
                            Screen.BALANCE -> BalanceScreen(store = store, onBack = { refreshKey++; currentScreen = Screen.DASHBOARD })
                        }
                    }
                }
            }
        }
    }
}
