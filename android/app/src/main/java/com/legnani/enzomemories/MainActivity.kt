package com.legnani.enzomemories

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {

    private lateinit var mediaController: AppMediaController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mantém a tela AMOLED do S24 Ultra acesa durante a experiência
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableImmersiveFullscreen()

        mediaController = AppMediaController(applicationContext)

        setContent {
            var splashFinished by remember { mutableStateOf(false) }

            if (!splashFinished) {
                GTAVISplashScreen(
                    controller = mediaController,
                    onFinished = { splashFinished = true }
                )
            } else {
                MainAppScreen(
                    controller = mediaController,
                    onReplayIntro = { splashFinished = false }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveFullscreen()
    }

    override fun onPause() {
        super.onPause()
        mediaController.pauseForBackground()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaController.release()
    }

    private fun enableImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
