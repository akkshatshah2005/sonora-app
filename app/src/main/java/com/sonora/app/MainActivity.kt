package com.sonora.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.sonora.app.ui.SonoraApp
import com.sonora.app.ui.SonoraViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: SonoraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestMaxRefreshRate120Hz()
        handleOAuthIntent(intent)

        setContent {
            SonoraApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOAuthIntent(intent)
    }

    /**
     * Locks the window preferred display mode to the highest available refresh rate
     * (120 Hz on Samsung Galaxy S23) for stutter-free animations and scrolling.
     */
    private fun requestMaxRefreshRate120Hz() {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else null
        val bestMode = display?.supportedModes?.maxByOrNull { it.refreshRate }
        if (bestMode != null) {
            val params: WindowManager.LayoutParams = window.attributes
            params.preferredDisplayModeId = bestMode.modeId
            window.attributes = params
        }
    }

    private fun handleOAuthIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "sonora" && uri.host == "callback") {
            val code = uri.getQueryParameter("code")
            if (!code.isNullOrBlank()) {
                viewModel.completeSpotifyPkceCallback(code)
            }
        }
    }
}
