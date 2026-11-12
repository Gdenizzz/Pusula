package com.pusula.app.admin

import androidx.compose.runtime.*
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.pusula.app.data.AccountApi
import com.pusula.app.data.awaitResult
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URLEncoder

internal data class ManagedAccount(
    val uid: String, val name: String, val email: String, val verified: Boolean,
    val disabled: Boolean, val isAdmin: Boolean, val createdAt: String, val lastSignInAt: String
)
internal data class AuditEntry(val id: String, val actorUid: String, val targetUid: String, val action: String, val result: String, val createdAt: Long)

internal class AdminAccounts {
    private var job: Job = SupervisorJob()
    private var scope = CoroutineScope(job + Dispatchers.Main.immediate)
    private var generation = 0
    var accounts by mutableStateOf<List<ManagedAccount>>(emptyList()); private set
    var entries by mutableStateOf<List<AuditEntry>>(emptyList()); private set
    var loading by mutableStateOf(false); private set
    var busy by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var message by mutableStateOf<String?>(null); private set
    var nextPage by mutableStateOf<String?>(null); private set

    fun start() { stop(); job = SupervisorJob(); scope = CoroutineScope(job + Dispatchers.Main.immediate) }
    fun stop() { generation++; job.cancel(); accounts = emptyList(); entries = emptyList(); loading = false; busy = false; error = null; message = null; nextPage = null }
    fun clearMessage() { error = null; message = null }
    private fun record(row: JSONObject) = ManagedAccount(row.getString("uid"), row.optString("name"), row.optString("email"), row.optBoolean("emailVerified"), row.optBoolean("disabled"), row.optBoolean("isAdmin"), row.optString("createdAt"), row.optString("lastSignInAt"))
    fun load(more: Boolean = false) {
        if (loading || busy || (more && nextPage == null)) return
        loading = true; error = null
        val token = generation; val cursor = if (more) nextPage else null
        scope.launch {
            try {
                val result = AccountApi.request("GET", "/v1/admin/users" + (cursor?.let { "?pageToken=" + URLEncoder.encode(it, "UTF-8") } ?: ""))
                if (token != generation) return@launch
                val rows = result.getJSONArray("users")
                val loaded = (0 until rows.length()).map { record(rows.getJSONObject(it)) }
                accounts = ((if (more) accounts else emptyList()) + loaded).distinctBy { it.uid }
                nextPage = result.optString("nextPageToken").takeUnless { it.isBlank() || it == "null" }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { if (token == generation) error = e.message ?: "Kullanıcılar alınamadı." }
            finally { if (token == generation) loading = false }
        }
    }
    fun loadAudit() {
        if (loading || busy) return
        loading = true; error = null; val token = generation
        scope.launch {
            try {
                val rows = AccountApi.request("GET", "/v1/admin/audit").getJSONArray("entries")
                if (token != generation) return@launch
                entries = (0 until rows.length()).map { i -> rows.getJSONObject(i).let { AuditEntry(it.getString("id"), it.optString("actorUid"), it.optString("targetUid"), it.optString("action"), it.optString("result"), it.optLong("createdAt")) } }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { if (token == generation) error = e.message ?: "İşlem geçmişi alınamadı." }
            finally { if (token == generation) loading = false }
        }
    }
    fun perform(account: ManagedAccount, action: String, name: String, email: String, confirmationEmail: String, password: String, onSuccess: () -> Unit) {
        if (busy || loading) return
        if (password.isBlank()) { error = "Güvenlik için kendi hesap şifreni gir."; return }
        busy = true; error = null; message = null; val token = generation
        scope.launch {
            try {
                val user = FirebaseAuth.getInstance().currentUser ?: error("Önce giriş yapmalısın.")
                user.reauthenticate(EmailAuthProvider.getCredential(user.email ?: error("E-posta bulunamadı."), password)).awaitResult()
                user.getIdToken(true).awaitResult()
                val path = "/v1/admin/users/" + URLEncoder.encode(account.uid, "UTF-8")
                val result = when (action) {
                    "edit" -> AccountApi.request("PUT", path, JSONObject().put("name", name).put("email", email), user)
                    "status" -> AccountApi.request("POST", "$path/status", JSONObject().put("disabled", !account.disabled), user)
                    "delete" -> AccountApi.request("DELETE", path, JSONObject().put("confirmationEmail", confirmationEmail), user)
                    else -> error("İşlem geçersiz.")
                }
                if (token != generation) return@launch
                message = result.optString("warning").ifBlank { when (action) { "edit" -> "Kullanıcı bilgileri güncellendi."; "delete" -> "Kullanıcı hesabı silindi."; else -> if (account.disabled) "Hesap yeniden açıldı." else "Hesap donduruldu." } }
                busy = false; onSuccess(); load()
            } catch (e: CancellationException) { throw e }
            catch (e: com.google.firebase.auth.FirebaseAuthException) { if (token == generation) error = "Şifre doğrulanamadı. Kendi hesap şifreni kontrol et." }
            catch (e: Exception) { if (token == generation) error = e.message ?: "İşlem tamamlanamadı." }
            finally { if (token == generation) busy = false }
        }
    }
}
