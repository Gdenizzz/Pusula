package com.pusula.app.ui.legal

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalUriHandler

/** Legal resources remain reachable before login and for unverified accounts. */
@Composable fun LegalLinks() {
    val uri = LocalUriHandler.current
    var error by remember { mutableStateOf<String?>(null) }
    fun open(path: String) {
        runCatching { uri.openUri("https://pusula-hesap-servisi.onrender.com$path") }
            .onFailure { error = "Bağlantı açılamadı. pusula-hesap-servisi.onrender.com adresini tarayıcıdan açabilirsin." }
    }
    Column {
        TextButton(onClick = { open("/privacy") }) { Text("Gizlilik politikası") }
        TextButton(onClick = { open("/delete-account") }) { Text("Hesap silme ve destek") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
