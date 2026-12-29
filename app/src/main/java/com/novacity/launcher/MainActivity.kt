package com.novacity.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.novacity.launcher.ui.NovaTheme

class MainActivity : ComponentActivity() {

    private val pendingToken = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        readToken(intent)

        setContent {
            NovaTheme {
                NovaApp(
                    newToken = pendingToken.value,
                    onTokenConsumed = { pendingToken.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readToken(intent)
    }

    /** novacity://discord-auth?token=XXXX */
    private fun readToken(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "novacity" && data.host == "discord-auth") {
            data.getQueryParameter("token")?.takeIf { it.isNotBlank() }?.let { pendingToken.value = it }
        }
    }
}
