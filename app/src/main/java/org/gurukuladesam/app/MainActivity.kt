package org.gurukuladesam.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import org.gurukuladesam.app.ui.GkdApp
import org.gurukuladesam.app.ui.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val deepLinkUrl = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.dataString

        setContent {
            val app = application as GkdApplication
            val vm: MainViewModel = viewModel(
                factory = MainViewModel.factory(app.repository, app.prefs, app.audioPlayer, app.speechHelper)
            )
            GkdApp(viewModel = vm, initialDeepLink = deepLinkUrl)
        }
    }
}
