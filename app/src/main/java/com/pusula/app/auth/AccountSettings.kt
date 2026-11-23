package com.pusula.app.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.pusula.app.data.LocalPreferences
import com.pusula.app.updates.AppUpdateStatus
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable fun AccountSettings(controller: AuthController, account: Account, isAdmin: Boolean = false) {
    val context = LocalContext.current
    var settings by remember(account.uid) { mutableStateOf(false) }
    var confirmation by remember(account.uid) { mutableStateOf<String?>(null) }
    var name by remember(account.uid, account.name) { mutableStateOf(account.name) }
    AccountSummary(account, isAdmin, controller.busy,
        onSettings = { controller.clearMessage(); settings = true },
        onSignOut = { controller.clearMessage(); confirmation = "logout" })
    AppUpdateStatus()
    if (settings && confirmation == null) AlertDialog(
        onDismissRequest = { if (!controller.busy) { settings = false; name = account.name } },
        title = { Text("Hesap ayarları") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Kişisel bilgiler", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(name, { name = it }, label = { Text("Ad soyad") }, enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { controller.updateName(name) }, enabled = !controller.busy && name.trim() != account.name, modifier = Modifier.fillMaxWidth()) { Text("Ad soyadı kaydet") }
                Text(account.email)
                OutlinedButton(onClick = { controller.clearMessage(); confirmation = "email" }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("E-posta adresini değiştir") }
                TextButton(onClick = { controller.reloadAccount() }, enabled = !controller.busy) { Text("E-posta değişikliğini kontrol et") }
                HorizontalDivider()
                Text("Hesap güvenliği", style = MaterialTheme.typography.titleSmall)
                OutlinedButton(onClick = { controller.clearMessage(); confirmation = "reset" }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Şifre sıfırlama seçenekleri") }
                HorizontalDivider()
                Text("Üyelik", style = MaterialTheme.typography.titleSmall)
                Text(if (isAdmin) "Yönetici hesabı bu ekrandan pasifleştirilemez." else "Hesabını geçici olarak kapatabilirsin. Yeniden açılması için yöneticiyle iletişime geçmen gerekir.", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { controller.clearMessage(); confirmation = "deactivate" }, enabled = !controller.busy && !isAdmin, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth()) { Text("Hesabımı pasifleştir…") }
                OutlinedButton(onClick = { controller.clearMessage(); confirmation = "delete" }, enabled = !controller.busy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth()) { Text("Hesabımı kalıcı olarak sil…") }
                if (controller.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                controller.message?.let { Text(it, color = if (controller.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
            }
        },
        confirmButton = { TextButton(onClick = { settings = false; name = account.name }, enabled = !controller.busy) { Text("Kapat") } }
    )
    confirmation?.let { action ->
        key(action, account.uid) {
            // Passwords deliberately stay out of saved state and are cleared on dismissal/success.
            var password by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }
            val secure = action in setOf("email", "deactivate", "delete")
            AlertDialog(
                onDismissRequest = { if (!controller.busy) { password = ""; confirmation = null; controller.clearMessage() } },
                title = { Text(when (action) { "email" -> "E-posta adresini değiştir"; "deactivate" -> "Hesabını pasifleştir"; "delete" -> "Hesabını kalıcı olarak sil"; "reset" -> "Sıfırlama e-postası gönderilsin mi?"; else -> "Çıkış yapmak istiyor musun?" }) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(when (action) {
                            "email" -> "Yeni adresine doğrulama bağlantısı gönderilir. Bağlantıyı açana kadar mevcut adresin geçerlidir."
                            "delete" -> "Hesabın, kişisel profilin, siparişlerin ve ilişkili yönetim kayıtların silinir. Yöneticiysen bu yetkin de kaldırılır. Bu işlem geri alınamaz. E-posta adresini tekrar yazarak ve mevcut şifrenle onayla.\n\nEski oturumları engelleyen kimlik/durum kaydı 24 saat sonra sunucu bakımında temizlenir. Kendi kaydettiğin PDF dosyaları ve diğer cihazların yerel verileri ayrıca silinmelidir."
                            "deactivate" -> "Oturumun kapatılır ve hesabına erişim durdurulur. Siparişlerin korunur. Hesabını daha sonra yönetici yeniden açabilir."
                            "reset" -> "Bağlantı ${account.email} adresine gönderilecek. Şifren yalnızca bağlantı üzerinden yeni şifre kaydettiğinde değişir."
                            else -> "${account.email} hesabından çıkış yapılacak. Sepetin hesabına bağlı olarak saklanır."
                        })
                        if (action == "email" || action == "delete") OutlinedTextField(email, { email = it }, label = { Text(if (action == "delete") "Hesabının e-posta adresini tekrar yaz" else "Yeni e-posta adresi") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (secure) OutlinedTextField(password, { password = it }, label = { Text("Mevcut şifren") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (controller.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                        controller.message?.let { Text(it, color = if (controller.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
                    }
                },
                confirmButton = { Button(onClick = {
                    when (action) {
                        "email" -> controller.changeEmail(email, password) { password = ""; confirmation = null }
                        "delete" -> controller.deleteAccount(password, email) {
                            LocalPreferences(context, account.uid).clearAccount()
                            password = ""; email = ""; settings = false; confirmation = null
                        }
                        "deactivate" -> controller.deactivate(password)
                        "reset" -> { controller.resetPassword(account.email); confirmation = null }
                        else -> { settings = false; password = ""; controller.signOut(); confirmation = null }
                    }
                }, enabled = !controller.busy && (!secure || password.isNotBlank()) && (action !in setOf("email", "delete") || email.isNotBlank()), colors = if (action in setOf("deactivate", "delete")) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) else ButtonDefaults.buttonColors()) { Text(when { controller.busy -> "İşleniyor…"; action == "email" -> "Doğrulama bağlantısı gönder"; action == "deactivate" -> "Evet, pasifleştir"; action == "delete" -> "Evet, kalıcı olarak sil"; action == "reset" -> "E-postayı gönder"; else -> "Evet, çıkış yap" }) } },
                dismissButton = { OutlinedButton(onClick = { password = ""; confirmation = null; controller.clearMessage() }, enabled = !controller.busy) { Text("Vazgeç") } }
            )
        }
    }
}
