package com.memories.widget

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.memories.widget.ui.AppNav
import com.memories.widget.ui.OpenRequest
import com.memories.widget.ui.SettingsStore
import com.memories.widget.ui.theme.MemoriesTheme

class MainActivity : ComponentActivity() {

    private val openRequest = mutableStateOf<OpenRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openRequest.value = intent.toOpenRequest()
        setContent {
            MemoriesTheme(holiday = SettingsStore.holidayActive) {
                AppRoot(openRequest)
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun AppRoot(openRequest: androidx.compose.runtime.MutableState<OpenRequest?>) {
        val background by animateColorAsState(
            targetValue = MaterialTheme.colorScheme.background,
            animationSpec = tween(500),
            label = "appBackground"
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background
        ) {
            AppNav(openRequest)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openRequest.value = intent.toOpenRequest()
    }

    private fun Intent.toOpenRequest(): OpenRequest? {
        val photoId = getLongExtra(EXTRA_PHOTO_ID, -1L)
        if (photoId <= 0L) return null
        return OpenRequest(photoId)
    }

    companion object {
        const val ACTION_OPEN_FROM_WIDGET = "com.memories.widget.OPEN_FROM_WIDGET"
        const val EXTRA_WIDGET_ID = "extra_widget_id"
        const val EXTRA_PHOTO_ID = "extra_photo_id"
    }
}
