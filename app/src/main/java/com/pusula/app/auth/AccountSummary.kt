package com.pusula.app.auth
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
@Composable internal fun AccountSummary(account: Account, isAdmin: Boolean, busy: Boolean = false, onSettings: () -> Unit, onSignOut: () -> Unit) {
    Text(account.name.ifBlank { "Pusula hesabım" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(account.email)
    Text(if (isAdmin) "Yönetici · E-posta doğrulandı" else "✓ E-posta doğrulandı", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    OutlinedButton(onClick = { onSettings() }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Hesap ayarları →") }
    OutlinedButton(
        onClick = { onSignOut() },
        enabled = !busy,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) {
        Icon(androidx.compose.ui.res.painterResource(com.pusula.app.R.drawable.ic_nav_logout), contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text("Çıkış yap")
    }

}
