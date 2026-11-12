package com.pusula.app.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pusula.app.data.orderTime
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun AdminDashboard(productCount: Int, pendingOrders: Int, onSection: (String) -> Unit, onProfile: () -> Unit, onSeed: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Yönetim paneli", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Ürünleri, kullanıcıları ve siparişleri tek yerden yönet.")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Ürün" to productCount, "Bekleyen sipariş" to pendingOrders).forEach { (label, count) ->
                Card(Modifier.weight(1f)) { Column(Modifier.padding(18.dp)) { Text("$count", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text(label, style = MaterialTheme.typography.bodySmall) } }
            }
        }
        listOf("products" to "Ürün yönetimi", "users" to "Kullanıcı yönetimi", "camps" to "Kamp alanları", "orders" to "Sipariş yönetimi", "audit" to "İşlem geçmişi").forEach { (section, title) ->
            FilledTonalButton(onClick = { onSection(section) }, modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(title); Text("→") }
            }
        }
        OutlinedButton(onClick = onProfile, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Kendi profilim") }
        HorizontalDivider()
        Text("Veri araçları", style = MaterialTheme.typography.titleSmall)
        OutlinedButton(onClick = onSeed, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Eksik örnek ürünleri ekle…") }
    }
}

@Composable
internal fun AdminUsers(controller: AdminAccounts, ownUid: String) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Tümü") }
    var operation by remember { mutableStateOf<Pair<ManagedAccount, String>?>(null) }
    LaunchedEffect(controller) { controller.load() }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Kullanıcı yönetimi", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Kullanıcıları düzenle, dondur veya yeniden etkinleştir. Yönetici hesapları korunur.")
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Yüklenen kullanıcılarda ad veya e-posta ara") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Tümü", "Aktif", "Pasif", "Yönetici").forEach { value -> FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(value) }) }
        }
        Text("${controller.accounts.size} hesap yüklendi", style = MaterialTheme.typography.labelMedium)
        if (controller.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (operation == null) controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        controller.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        OutlinedButton(onClick = { controller.load() }, enabled = !controller.loading && !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Listeyi yenile") }
        val visible = controller.accounts.filter { account ->
            (account.name.contains(query, true) || account.email.contains(query, true)) && when (filter) { "Aktif" -> !account.disabled; "Pasif" -> account.disabled; "Yönetici" -> account.isAdmin; else -> true }
        }
        if (visible.isEmpty() && !controller.loading && controller.error == null) Text("Bu filtrelere uygun hesap yok.")
        visible.forEach { account ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(account.name.ifBlank { "Ad soyad belirtilmemiş" }, style = MaterialTheme.typography.titleMedium)
                    Text(account.email)
                    Text((if (account.isAdmin) "Yönetici" else "Kullanıcı") + " · " + (if (account.disabled) "Pasif" else "Aktif"), color = if (account.disabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    Text(if (account.verified) "E-posta doğrulanmış" else "E-posta doğrulaması bekleniyor", style = MaterialTheme.typography.bodySmall)
                    if (account.createdAt.isNotBlank()) Text("Kayıt: ${accountDate(account.createdAt)}", style = MaterialTheme.typography.bodySmall)
                    if (account.lastSignInAt.isNotBlank()) Text("Son giriş: ${accountDate(account.lastSignInAt)}", style = MaterialTheme.typography.bodySmall)
                    val editable = !account.isAdmin && account.uid != ownUid && !controller.busy && !controller.loading
                    if (!editable && (account.isAdmin || account.uid == ownUid)) Text("Bu hesap profil ayarlarından yönetilir.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { controller.clearMessage(); operation = account to "edit" }, enabled = editable, modifier = Modifier.fillMaxWidth()) { Text("Bilgileri düzenle") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { controller.clearMessage(); operation = account to "status" }, enabled = editable, modifier = Modifier.weight(1f)) { Text(if (account.disabled) "Yeniden aç" else "Dondur") }
                        TextButton(onClick = { controller.clearMessage(); operation = account to "delete" }, enabled = editable, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Sil…") }
                    }
                }
            }
        }
        if (controller.nextPage != null) OutlinedButton(onClick = { controller.load(more = true) }, enabled = !controller.loading && !controller.busy, modifier = Modifier.fillMaxWidth()) { Text("Daha fazla kullanıcı yükle") }
    }
    operation?.let { (account, action) ->
        key(account.uid, action) {
            var name by remember { mutableStateOf(account.name) }
            var email by remember { mutableStateOf(account.email) }
            var confirmation by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { if (!controller.busy) { password = ""; operation = null; controller.clearMessage() } },
                title = { Text(when (action) { "edit" -> "Kullanıcı bilgileri"; "delete" -> "Hesabı kalıcı olarak sil"; else -> if (account.disabled) "Hesabı yeniden aç" else "Hesabı dondur" }) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(account.email)
                        when (action) {
                            "edit" -> {
                                OutlinedTextField(name, { name = it }, label = { Text("Ad soyad") }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(email, { email = it }, label = { Text("E-posta") }, enabled = !controller.busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
                                Text("E-posta değişirse kullanıcının yeni adresini doğrulaması gerekir.", style = MaterialTheme.typography.bodySmall)
                            }
                            "delete" -> {
                                Text("Hesap girişi kalıcı olarak silinir. Sipariş geçmişi korunur. İşlem geri alınamaz.")
                                OutlinedTextField(confirmation, { confirmation = it }, label = { Text("Hesabın e-postasını tekrar yaz") }, enabled = !controller.busy, modifier = Modifier.fillMaxWidth())
                            }
                            else -> Text(if (account.disabled) "Kullanıcı yeniden giriş yapabilir." else "Kullanıcının oturumu ve korunan verilere erişimi kapatılır. Daha sonra buradan yeniden açabilirsin.")
                        }
                        OutlinedTextField(password, { password = it }, label = { Text("Kendi yönetici şifren") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), enabled = !controller.busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                        controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (controller.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                },
                confirmButton = { Button(onClick = { controller.perform(account, action, name, email, confirmation, password) { password = ""; operation = null } }, enabled = !controller.busy && password.isNotBlank() && (action != "delete" || confirmation.trim().equals(account.email, true)), colors = if (action == "delete") ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) else ButtonDefaults.buttonColors()) { Text(if (controller.busy) "İşleniyor…" else if (action == "delete") "Kalıcı olarak sil" else "Onayla") } },
                dismissButton = { OutlinedButton(onClick = { password = ""; operation = null; controller.clearMessage() }, enabled = !controller.busy) { Text("Vazgeç") } }
            )
        }
    }
}

private fun accountDate(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Istanbul")).format(Instant.parse(value))
}.getOrDefault("Belirtilmemiş")

@Composable
internal fun AdminAudit(controller: AdminAccounts) {
    LaunchedEffect(controller) { controller.loadAudit() }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("İşlem geçmişi", style = MaterialTheme.typography.headlineMedium)
        Text("Son 30 hesap yönetimi işlemi. Şifreler kaydedilmez.")
        OutlinedButton(onClick = controller::loadAudit, enabled = !controller.loading && !controller.busy) { Text("Yenile") }
        if (controller.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        controller.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (controller.entries.isEmpty() && !controller.loading && controller.error == null) Text("Henüz işlem kaydı yok.")
        controller.entries.forEach { entry ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(when (entry.action) { "profile_updated" -> "Kullanıcı bilgileri güncellendi"; "account_disabled" -> "Hesap donduruldu"; "account_enabled" -> "Hesap yeniden açıldı"; "account_deleted" -> "Hesap silindi"; "self_deactivated" -> "Kullanıcı hesabını pasifleştirdi"; else -> "Hesap işlemi" }, style = MaterialTheme.typography.titleSmall)
                    Text(when (entry.result) { "completed" -> "Tamamlandı"; "failed" -> "Tamamlanamadı"; else -> "Başlatıldı; sonucu henüz kaydedilmedi" })
                    Text("Hesap: ${entry.targetUid}", style = MaterialTheme.typography.bodySmall)
                    Text("İşlemi yapan: ${entry.actorUid}", style = MaterialTheme.typography.bodySmall)
                    if (entry.createdAt > 0) Text(orderTime(entry.createdAt), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
