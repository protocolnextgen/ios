package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SessionStore
import com.example.data.local.queue.SubmissionQueueManager
import com.example.data.remote.ApiClientProvider
import com.example.data.repository.SkillFlexRepository
import com.example.notifications.NotificationHelper
import com.example.ui.AppViewModel
import com.example.ui.SkillFlexApp
import com.example.ui.theme.SkillFlexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.ensureChannels(applicationContext)
        NotificationHelper.handleLaunchIntent(intent)

        // Purge any orphaned temporary video recordings left in cache from crashed sessions
        runCatching {
            cacheDir.listFiles { file ->
                file.isFile && file.name.startsWith("skillflex_take_") && file.name.endsWith(".mp4")
            }?.forEach { it.delete() }
        }

        val sessionStore = SessionStore(applicationContext)
        val clientProvider = ApiClientProvider()
        val repository = SkillFlexRepository(sessionStore, clientProvider)
        val queueManager = SubmissionQueueManager(applicationContext)

        setContent {
            SkillFlexTheme {
                val appViewModel: AppViewModel = viewModel(
                    factory = AppViewModel.Factory(application, repository, queueManager),
                )
                SkillFlexApp(appViewModel = appViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationHelper.handleLaunchIntent(intent)
    }
}
