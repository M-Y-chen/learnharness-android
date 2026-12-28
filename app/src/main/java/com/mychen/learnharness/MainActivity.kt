package com.mychen.learnharness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.mychen.learnharness.ui.LearnHarnessApp
import com.mychen.learnharness.ui.MainViewModel
import com.mychen.learnharness.ui.theme.LearnHarnessTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val app = application as LearnHarnessApplication
        MainViewModel.Factory(
            repository = app.container.repository,
            settingsStorage = app.container.settingsStorage,
            chatService = app.container.chatService,
            voiceRecorder = app.container.voiceRecorder,
            asrService = app.container.asrService,
            accountDeps = app.container.accountDeps,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearnHarnessTheme {
                LearnHarnessApp(viewModel = viewModel)
            }
        }
    }
}
