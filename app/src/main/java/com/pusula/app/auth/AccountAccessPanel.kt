package com.pusula.app.auth

import com.pusula.app.ui.legal.LegalLinks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun AccountAccessPanel(controller: AuthController) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(if (controller.suspended) "Hesabın pasif" else "Hesap kontrolü", style = MaterialTheme.typography.headlineSmall)
            Text(when {
                controller.suspended -> "Bu hesap şu anda kullanıma kapalı. Yeniden açılması için yöneticiyle iletişime geçebilirsin."
                controller.accessError != null -> controller.accessError.orEmpty()
                else -> "Hesabının erişim durumu kontrol ediliyor…"
            })
            if (controller.checkingAccess) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (!controller.suspended) OutlinedButton(onClick = controller::retryAccess, modifier = Modifier.fillMaxWidth()) { Text("Yeniden kontrol et") }
            LegalLinks()
            Button(onClick = controller::signOut, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Giriş ekranına dön") }
        }
    }
}
