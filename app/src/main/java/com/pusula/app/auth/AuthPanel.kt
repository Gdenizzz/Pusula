package com.pusula.app.auth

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
fun AuthPanel(controller: AuthController) {
    var mode by remember { mutableStateOf("login") }
    var email by remember { mutableStateOf("") }
    // Deliberately not rememberSaveable: passwords should not enter saved instance state.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var name by remember(controller.account?.uid, controller.account?.name) { mutableStateOf(controller.account?.name.orEmpty()) }
    var showPassword by remember { mutableStateOf(false) }
    val account = controller.account
    LaunchedEffect(account?.uid) { password = ""; confirmation = "" }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (mode == "reset") {
                Text("Şifreni sıfırla", style = MaterialTheme.typography.titleLarge)
                Text("E-posta adresine şifre değiştirme bağlantısı göndereceğiz. Bu işlem e-posta doğrulamasından ayrıdır.")
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-posta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { controller.resetPassword(email) }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Şifre sıfırlama bağlantısı gönder") }
                TextButton(onClick = { mode = "login"; controller.clearMessage() }, enabled = !controller.busy) { Text(if (account == null) "Girişe dön" else "Hesabıma dön") }
            } else if (account != null && !account.emailVerified) {
                Text("E-postanı doğrula", style = MaterialTheme.typography.titleLarge)
                Text("Pusula'ya devam etmek için e-postandaki doğrulama bağlantısına tıkla.")
                Text(account.email, style = MaterialTheme.typography.titleMedium)
                Text("Gelen kutunda bulamazsan spam klasörünü kontrol et. Bağlantıyı tarayıcıda açtıktan sonra buraya dön.")
                Button(onClick = { controller.checkVerification() }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("E-postamı doğruladım · Kontrol et") }
                OutlinedButton(onClick = { controller.sendVerification() }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Doğrulama e-postasını tekrar gönder") }
                TextButton(onClick = { email = account.email; mode = "reset"; controller.clearMessage() }, enabled = !controller.busy) { Text("Şifremi unuttum") }
                TextButton(onClick = { controller.signOut(); mode = "login"; email = "" }, enabled = !controller.busy) { Text("Başka hesapla giriş yap") }
            } else if (account != null) {
                Text("Hesabım", style = MaterialTheme.typography.titleLarge)
                Text(account.email)
                Text("✓ E-posta doğrulandı", color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ad soyad") }, enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { controller.updateName(name) }, enabled = !controller.busy && name.trim() != account.name, modifier = Modifier.fillMaxWidth()) { Text("Ad soyadını kaydet") }
                OutlinedButton(onClick = { email = account.email; mode = "reset"; controller.clearMessage() }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Şifremi sıfırla") }
                TextButton(onClick = { controller.signOut(); mode = "login"; email = ""; name = "" }, enabled = !controller.busy) { Text("Çıkış yap") }
            } else {
                Text(when (mode) { "register" -> "Hesap oluştur"; "reset" -> "Şifreni sıfırla"; else -> "Pusula'ya giriş yap" }, style = MaterialTheme.typography.titleLarge)
                if (mode == "register") OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ad soyad") }, enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-posta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (mode != "reset") {
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Şifre") }, visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (mode == "register") OutlinedTextField(value = confirmation, onValueChange = { confirmation = it }, label = { Text("Şifre tekrar") }, visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = { showPassword = !showPassword }) { Text(if (showPassword) "Şifreyi gizle" else "Şifreyi göster") }
                }
                Button(onClick = {
                    when (mode) {
                        "register" -> controller.register(name, email, password, confirmation)
                        "reset" -> controller.resetPassword(email)
                        else -> controller.signIn(email, password)
                    }
                }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(when (mode) { "register" -> "Kayıt ol"; "reset" -> "Sıfırlama e-postası gönder"; else -> "Giriş yap" })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { mode = if (mode == "login") "register" else "login"; password = ""; confirmation = ""; controller.clearMessage() }, enabled = !controller.busy) { Text(if (mode == "login") "Hesap oluştur" else "Girişe dön") }
                    if (mode == "login") TextButton(onClick = { mode = "reset"; password = ""; controller.clearMessage() }, enabled = !controller.busy) { Text("Şifremi unuttum") }
                }
            }
            if (controller.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            controller.message?.let { Text(it, color = if (controller.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
        }
    }
}
