package com.pusula.app.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable fun AccountSettings(controller: AuthController, account: Account) {
    var settings by remember(account.uid) { mutableStateOf(false) }
    var confirmation by remember(account.uid) { mutableStateOf<String?>(null) }
    var name by remember(account.uid, account.name) { mutableStateOf(account.name) }
    Text(account.name.ifBlank { "Pusula hesabım" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(account.email, style = MaterialTheme.typography.bodyMedium)
    Text("✓ E-posta doğrulandı", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    OutlinedButton(onClick = { controller.clearMessage(); settings = true }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Hesap ayarları →") }
    if (settings && confirmation == null) AlertDialog(
        onDismissRequest = { if (!controller.busy) { settings = false; name = account.name } },
        title = { Text("Hesap ayarları") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Kişisel bilgiler", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ad soyad") }, enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { controller.updateName(name) }, enabled = !controller.busy && name.trim() != account.name, modifier = Modifier.fillMaxWidth()) { Text("Değişikliği kaydet") }
                HorizontalDivider()
                Text("Hesap güvenliği", style = MaterialTheme.typography.titleSmall)
                Text("Şifreni değiştirmek için e-postana bir sıfırlama bağlantısı gönderebilirsin.")
                OutlinedButton(onClick = { controller.clearMessage(); confirmation = "reset" }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Şifre sıfırlama seçenekleri") }
                HorizontalDivider()
                Text("Oturum", style = MaterialTheme.typography.titleSmall)
                Text("Çıkış yaptığında yeniden giriş yapman gerekir. Sepetin hesabına bağlı olarak saklanır.")
                OutlinedButton(onClick = { controller.clearMessage(); confirmation = "logout" }, enabled = !controller.busy, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Çıkış yap…") }
                if (controller.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                controller.message?.let { Text(it, color = if (controller.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
            }
        },
        confirmButton = { TextButton(onClick = { settings = false; name = account.name }, enabled = !controller.busy) { Text("Kapat") } }
    )
    confirmation?.let { action ->
        val reset = action == "reset"
        AlertDialog(
            onDismissRequest = { if (!controller.busy) confirmation = null },
            title = { Text(if (reset) "Sıfırlama e-postası gönderilsin mi?" else "Çıkış yapmak istiyor musun?") },
            text = { Text(if (reset) "Bağlantı ${account.email} adresine gönderilecek. Şifren yalnızca e-postadaki bağlantıdan yeni bir şifre kaydettiğinde değişir." else "${account.email} hesabındaki oturumun kapanacak. Pusula'yı kullanmak için yeniden giriş yapmalısın.") },
            confirmButton = { Button(onClick = {
                if (reset) controller.resetPassword(account.email)
                else { settings = false; controller.signOut() }
                confirmation = null
            }, enabled = !controller.busy, colors = if (reset) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (reset) "E-postayı gönder" else "Evet, çıkış yap") } },
            dismissButton = { OutlinedButton(onClick = { confirmation = null }, enabled = !controller.busy) { Text("Vazgeç") } }
        )
    }
}
