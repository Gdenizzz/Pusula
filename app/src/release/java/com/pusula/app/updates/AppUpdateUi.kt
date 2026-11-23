package com.pusula.app.updates

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.pusula.app.BuildConfig

// Store builds use Google Play's own distribution. No external updater is compiled here.
@Composable fun AppUpdatePrompt() = Unit
@Composable fun AppUpdateStatus() { Text("Pusula · Sürüm ${BuildConfig.VERSION_NAME}") }
