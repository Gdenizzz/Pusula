package com.pusula.app.updates

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pusula.app.BuildConfig
import java.security.MessageDigest

@Suppress("DEPRECATION")
internal fun installedSigningCertificate(context: Context): String {
    val signatures = if (Build.VERSION.SDK_INT >= 28) context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners
        else context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
    require(signatures?.size == 1) { "Kurulum imzası doğrulanamadı." }
    return MessageDigest.getInstance("SHA-256").digest(signatures.single().toByteArray()).joinToString("") { "%02x".format(it) }
}

@Composable private fun updateViewModel(): AppUpdateViewModel? {
    if (LocalInspectionMode.current) return null
    val context = LocalContext.current
    val activity = context as? ComponentActivity ?: return null
    return remember(activity) {
        ViewModelProvider(activity, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AppUpdateViewModel::class.java))
                @Suppress("UNCHECKED_CAST")
                return AppUpdateViewModel(HttpAppUpdateRepository(), BuildConfig.VERSION_CODE.toLong(), Build.VERSION.SDK_INT, installedSigningCertificate(context)) as T
            }
        })[AppUpdateViewModel::class.java]
    }
}

@Composable fun AppUpdatePrompt() {
    val vm = updateViewModel() ?: return
    val state by vm.state.collectAsState()
    val links = LocalUriHandler.current
    var linkError by remember { mutableStateOf(false) }
    if (state.showPrompt && state.decision == UpdateDecision.AVAILABLE) {
        val update = state.update ?: return
        AlertDialog(onDismissRequest = vm::dismiss,
            title = { Text("Pusula'nın yeni sürümü hazır") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${BuildConfig.VERSION_NAME} → ${update.versionName}")
                update.notes.forEach { Text("• $it") }
                Text("İndirme tarayıcıda açılır. Ardından Android güncelleme kurulumu için onayını ister. Uygulamayı silmen gerekmez.", style = MaterialTheme.typography.bodyMedium)
                if (linkError) Text("İndirme açılamadı. Tarayıcıdan pusula-hesap-servisi.onrender.com/download adresini kullanabilirsin.", color = MaterialTheme.colorScheme.error)
            } },
            confirmButton = { Button(onClick = {
                runCatching { links.openUri(update.downloadUrl) }.onSuccess { vm.dismiss() }.onFailure { linkError = true }
            }) { Text("Güncellemeyi indir") } },
            dismissButton = { TextButton(onClick = vm::dismiss) { Text("Daha sonra") } })
    }
}

@Composable fun AppUpdateStatus() {
    val vm = updateViewModel()
    val state = vm?.state?.collectAsState()?.value ?: AppUpdateState()
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Uygulama güncellemeleri", style = MaterialTheme.typography.titleMedium)
        Text("Sürüm ${BuildConfig.VERSION_NAME}")
        when (state.decision) {
            UpdateDecision.AVAILABLE -> Text("${state.update?.versionName} sürümü indirilebilir.")
            UpdateDecision.CURRENT -> if (state.checkedByUser) Text("Güncel sürümü kullanıyorsun.")
            UpdateDecision.UNSUPPORTED_ANDROID -> Text("Yeni sürüm telefonunun Android sürümünü desteklemiyor.")
            UpdateDecision.INCOMPATIBLE_SIGNATURE -> Text("Bu kurulumun imzası güncellemeyle eşleşmiyor. Uygulamayı silmeden kurulum kaynağını kontrol et.", color = MaterialTheme.colorScheme.error)
            null -> Unit
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = { vm?.check() }, enabled = vm != null && !state.checking, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.checking) "Kontrol ediliyor…" else "Güncellemeleri kontrol et")
        }
        if (state.checking) LinearProgressIndicator(Modifier.fillMaxWidth())
    } }
}
