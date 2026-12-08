package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reminder.ReminderNotificationHelper
import com.example.ui.MedReminderScreen
import com.example.ui.MedReminderViewModel
import com.example.ui.components.SplashScreen
import com.example.ui.theme.MedReminderTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val pendingNotificationReminderId = mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractNotificationReminderId(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            MedReminderTheme {
                val medReminderViewModel: MedReminderViewModel = viewModel()
                var showSplash by rememberSaveable { mutableStateOf(true) }
                val notificationReminderId by pendingNotificationReminderId

                LaunchedEffect(Unit) {
                    if (showSplash) {
                        delay(2000L)
                        showSplash = false
                    }
                }

                LaunchedEffect(notificationReminderId, showSplash) {
                    if (!showSplash && notificationReminderId > 0L) {
                        medReminderViewModel.openReminderFromNotification(notificationReminderId)
                        pendingNotificationReminderId.longValue = -1L
                    }
                }

                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 420),
                    label = "splash_to_main"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen()
                    } else {
                        MedReminderScreen(viewModel = medReminderViewModel)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationReminderId(intent)
    }

    private fun extractNotificationReminderId(intent: Intent?) {
        val reminderId = intent?.getLongExtra(
            ReminderNotificationHelper.EXTRA_OPEN_REMINDER_ID,
            -1L
        ) ?: -1L
        if (reminderId > 0L) {
            pendingNotificationReminderId.longValue = reminderId
        }
    }
}