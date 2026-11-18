package com.pusula.app.auth

import com.pusula.app.ui.legal.LegalLinks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AuthPanel(controller: AuthController, mode: String = "login", isAdmin: Boolean = false, onModeChange: (String) -> Unit = {}) {
    AuthPanelContent(
        account = controller.account, busy = controller.busy,
        message = controller.message, isError = controller.isError,
        mode = mode, onModeChange = onModeChange,
        onResetPassword = controller::resetPassword, onCheckVerification = controller::checkVerification,
        onSendVerification = controller::sendVerification, onSignOut = controller::signOut,
        onClearMessage = controller::clearMessage, onRegister = controller::register,
        onSignIn = controller::signIn,
        accountSettings = { account -> AccountSettings(controller, account, isAdmin) }
    )
}

@Composable
internal fun AuthPanelContent(
    account: Account? = null, busy: Boolean = false, message: String? = null, isError: Boolean = false,
    mode: String = "login", onModeChange: (String) -> Unit = {},
    onResetPassword: (String) -> Unit = {}, onCheckVerification: () -> Unit = {},
    onSendVerification: () -> Unit = {}, onSignOut: () -> Unit = {}, onClearMessage: () -> Unit = {},
    onRegister: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSignIn: (String, String) -> Unit = { _, _ -> },
    accountSettings: @Composable (Account) -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    // Deliberately not rememberSaveable: passwords should not enter saved instance state.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var name by remember(account?.uid, account?.name) { mutableStateOf(account?.name.orEmpty()) }
    var showPassword by remember { mutableStateOf(false) }
    LaunchedEffect(account?.uid) { password = ""; confirmation = "" }

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (mode == "reset") {
                Text("Şifreni sıfırla", style = MaterialTheme.typography.titleLarge)
                Text("E-posta adresine şifre değiştirme bağlantısı göndereceğiz. Bu işlem e-posta doğrulamasından ayrıdır.")
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-posta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onResetPassword(email) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Şifre sıfırlama bağlantısı gönder") }
            } else if (account != null && !account.emailVerified) {
                Text("E-postanı doğrula", style = MaterialTheme.typography.titleLarge)
                Text("Pusula'ya devam etmek için e-postandaki doğrulama bağlantısına tıkla.")
                Text(account.email, style = MaterialTheme.typography.titleMedium)
                Text("Gelen kutunda bulamazsan spam klasörünü kontrol et. Bağlantıyı tarayıcıda açtıktan sonra buraya dön.")
                Button(onClick = { onCheckVerification() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("E-postamı doğruladım · Kontrol et") }
                OutlinedButton(onClick = { onSendVerification() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Doğrulama e-postası gönder") }
                TextButton(onClick = { email = account.email; onModeChange("reset"); onClearMessage() }, enabled = !busy) { Text("Şifremi unuttum") }
                TextButton(onClick = { onSignOut(); onModeChange("login"); email = "" }, enabled = !busy) { Text("Başka hesapla giriş yap") }
            } else if (account != null) {
                accountSettings(account)
            } else {
                Text(when (mode) { "register" -> "Hesap oluştur"; "reset" -> "Şifreni sıfırla"; else -> "Pusula'ya giriş yap" }, style = MaterialTheme.typography.titleLarge)
                if (mode == "register") OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ad soyad") }, enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-posta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (mode != "reset") {
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Şifre") }, visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (mode == "register") OutlinedTextField(value = confirmation, onValueChange = { confirmation = it }, label = { Text("Şifre tekrar") }, visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = { showPassword = !showPassword }) { Text(if (showPassword) "Şifreyi gizle" else "Şifreyi göster") }
                }
                Button(onClick = {
                    when (mode) {
                        "register" -> onRegister(name, email, password, confirmation)
                        "reset" -> onResetPassword(email)
                        else -> onSignIn(email, password)
                    }
                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(when (mode) { "register" -> "Kayıt ol"; "reset" -> "Sıfırlama e-postası gönder"; else -> "Giriş yap" })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (mode == "login") TextButton(onClick = { onModeChange("register"); password = ""; confirmation = ""; onClearMessage() }, enabled = !busy) { Text("Hesap oluştur") }
                    if (mode == "login") TextButton(onClick = { onModeChange("reset"); password = ""; onClearMessage() }, enabled = !busy) { Text("Şifremi unuttum") }
                }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            message?.let { Text(it, color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
            LegalLinks()
        }
    }
}
