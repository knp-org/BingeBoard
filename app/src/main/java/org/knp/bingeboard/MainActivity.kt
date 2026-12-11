package org.knp.bingeboard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import org.knp.bingeboard.data.repository.UserPreferencesRepository
import org.knp.bingeboard.navigation.BingeBoardNavGraph
import org.knp.bingeboard.navigation.ShowLink
import org.knp.bingeboard.notifications.NotificationChannels
import org.knp.bingeboard.ui.theme.BingeBoardTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    private var pendingShow by mutableStateOf<ShowLink?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result ignored — user can re-enable from system settings */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        NotificationChannels.ensureCreated(this)
        ensureNotificationPermission()

        // Opened from an "episode airing" notification: go to that show.
        // Skipped on recreation (rotation etc.) so it doesn't navigate twice.
        if (savedInstanceState == null) pendingShow = ShowLink.fromIntent(intent)

        setContent {
            BingeBoardTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BingeBoardNavGraph(
                        openShow = pendingShow,
                        onShowOpened = { pendingShow = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ShowLink.fromIntent(intent)?.let { pendingShow = it }
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
