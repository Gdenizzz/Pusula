package com.pusula.app.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.pusula.app.data.AccountApi
import com.pusula.app.data.awaitResult
import kotlinx.coroutines.*
import org.json.JSONObject

data class Account(val uid: String, val email: String, val name: String, val emailVerified: Boolean = false)

/** Passwords are sent to Firebase Authentication and never written to device storage. */
class AuthController {
    private val auth = FirebaseAuth.getInstance()
    var account by mutableStateOf<Account?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var isError by mutableStateOf(false)
        private set
    private var verificationSentAt = 0L
    private val listener = FirebaseAuth.AuthStateListener { refresh() }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var profileListener: ListenerRegistration? = null
    private var profileUid: String? = null
    var checkingAccess by mutableStateOf(false); private set
    var accessError by mutableStateOf<String?>(null); private set
    var suspended by mutableStateOf(false); private set
    val canUseApp: Boolean get() = account?.emailVerified == true && !checkingAccess && accessError == null && !suspended

    fun start() { auth.setLanguageCode("tr"); refresh(); auth.addAuthStateListener(listener) }
    fun stop() { auth.removeAuthStateListener(listener); profileListener?.remove(); profileListener = null; scope.cancel() }
    private fun refresh() {
        val user = auth.currentUser
        account = user?.let { Account(it.uid, it.email.orEmpty(), it.displayName.orEmpty(), it.isEmailVerified) }
        if (profileUid != user?.uid || (user?.isEmailVerified == true && profileListener == null)) {
            profileListener?.remove(); profileListener = null; profileUid = user?.uid
            checkingAccess = user?.isEmailVerified == true; accessError = null; suspended = false
            if (user?.isEmailVerified == true) {
                val uid = user.uid
                profileListener = FirebaseFirestore.getInstance().collection("users").document(uid)
                    .addSnapshotListener(MetadataChanges.INCLUDE) { document, error ->
                        if (auth.currentUser?.uid != uid) return@addSnapshotListener
                        if (error != null) {
                            checkingAccess = false
                            accessError = "Hesap durumu doğrulanamadı. Bağlantıyı ve güncel Firestore kurallarını kontrol et."
                        } else if (document != null) {
                            suspended = document.getString("status") in listOf("disabled", "deleted", "deleting")
                            if (!document.metadata.isFromCache) { checkingAccess = false; accessError = null }
                            document.getString("name")?.takeIf { it.isNotBlank() }?.let { name -> account = account?.copy(name = name) }
                        }
                    }
                syncProfile()
            }
        }
    }
    fun retryAccess() { profileListener?.remove(); profileListener = null; refresh() }
    private fun syncProfile() {
        val user = auth.currentUser ?: return
        if (!user.isEmailVerified) return
        scope.launch {
            try { AccountApi.request("POST", "/v1/me/sync", JSONObject(), user) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { /* Login does not depend on the local admin service being online. */ }
        }
    }
    fun reloadAccount(silent: Boolean = false) {
        val user = auth.currentUser ?: return
        if (!silent && !begin()) return
        scope.launch {
            try {
                user.reload().awaitResult(); user.getIdToken(true).awaitResult()
                if (auth.currentUser?.uid == user.uid) { refresh(); syncProfile(); if (!silent) { busy = false; message = "Hesap bilgilerin yenilendi." } }
            } catch (e: CancellationException) { throw e }
            catch (e: com.google.firebase.auth.FirebaseAuthInvalidUserException) { if (auth.currentUser?.uid == user.uid) { auth.signOut(); refresh(); if (!silent) fail(e) } }
            catch (e: Exception) { if (!silent && auth.currentUser?.uid == user.uid) fail(e) }
        }
    }
    fun changeEmail(newEmail: String, password: String, onSuccess: () -> Unit) {
        if (!begin()) return
        val user = auth.currentUser
        if (user == null) { invalid("Önce giriş yapmalısın."); return }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail.trim()).matches() || newEmail.trim().equals(user.email, true)) { invalid("Mevcut adresinden farklı, geçerli bir e-posta gir."); return }
        if (password.isBlank()) { invalid("Mevcut şifreni gir."); return }
        scope.launch {
            try {
                user.reauthenticate(EmailAuthProvider.getCredential(user.email.orEmpty(), password)).awaitResult()
                user.verifyBeforeUpdateEmail(newEmail.trim()).awaitResult()
                busy = false; message = "Yeni e-posta adresine doğrulama bağlantısı gönderildi. Bağlantıyı açtıktan sonra hesap bilgilerini yenile."; onSuccess()
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { fail(e) }
        }
    }
    fun deactivate(password: String) {
        if (!begin()) return
        val user = auth.currentUser
        if (user == null) { invalid("Önce giriş yapmalısın."); return }
        if (password.isBlank()) { invalid("Mevcut şifreni gir."); return }
        scope.launch {
            try {
                user.reauthenticate(EmailAuthProvider.getCredential(user.email.orEmpty(), password)).awaitResult()
                user.getIdToken(true).awaitResult()
                AccountApi.request("POST", "/v1/me/deactivate", JSONObject().put("confirm", true), user)
                busy = false; auth.signOut(); refresh(); clearMessage()
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { fail(e) }
        }
    }
    fun deleteAccount(password: String, confirmationEmail: String, onDeleted: () -> Unit) {
        if (!begin()) return
        val user = auth.currentUser
        if (user == null) { invalid("Önce giriş yapmalısın."); return }
        if (password.isBlank() || !confirmationEmail.trim().equals(user.email, true)) { invalid("Mevcut şifreni ve kendi e-posta adresini tekrar gir."); return }
        scope.launch {
            try {
                user.reauthenticate(EmailAuthProvider.getCredential(user.email.orEmpty(), password)).awaitResult()
                user.getIdToken(true).awaitResult()
                val result = AccountApi.request("POST", "/v1/me/delete", JSONObject().put("confirm", true).put("confirmationEmail", confirmationEmail.trim()), user)
                check(result.optBoolean("deleted") || result.optBoolean("deletionPending")) { "Silme sonucu doğrulanamadı. Yeniden kontrol et." }
                onDeleted()
                busy = false; auth.signOut(); refresh()
                isError = false; message = result.optString("message", "Hesap silme isteğin alındı.")
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { fail(e) }
        }
    }
    fun clearMessage() { message = null; isError = false }
    private fun fail(error: Exception?) {
        busy = false
        isError = true
        message = when {
            error is FirebaseNetworkException -> "İnternet bağlantını kontrol edip yeniden dene."
            error is FirebaseTooManyRequestsException -> "Çok fazla deneme yapıldı. Biraz sonra yeniden dene."
            error is FirebaseAuthException -> when (error.errorCode) {
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Bu e-posta ile bir hesap mevcut. Giriş yapmayı deneyebilirsin."
                "ERROR_WEAK_PASSWORD" -> "Şifre yeterince güçlü değil. Daha uzun bir şifre seç."
                "ERROR_INVALID_EMAIL" -> "Geçerli bir e-posta adresi gir."
                "ERROR_OPERATION_NOT_ALLOWED" -> "E-posta/şifre girişi Firebase panelinde etkinleştirilmeli."
                "ERROR_USER_DISABLED" -> "Bu hesap devre dışı bırakılmış."
                "ERROR_REQUIRES_RECENT_LOGIN" -> "Bu işlem için çıkış yapıp yeniden giriş yapmalısın."
                else -> "İşlem tamamlanamadı. Bilgilerini kontrol edip yeniden dene."
            }
            else -> error?.message ?: "İşlem tamamlanamadı. Yeniden deneyebilirsin."
        }
    }
    private fun begin(): Boolean {
        if (busy) return false
        clearMessage(); busy = true
        return true
    }
    private fun invalid(text: String) { busy = false; isError = true; message = text }

    fun signIn(email: String, password: String) {
        if (!begin()) return
        if (email.isBlank() || password.isEmpty()) { invalid("E-posta ve şifreni gir."); return }
        auth.signInWithEmailAndPassword(email.trim(), password).addOnCompleteListener { result ->
            if (result.isSuccessful) { refresh(); busy = false; message = "Giriş yapıldı." } else fail(result.exception)
        }
    }
    fun register(name: String, email: String, password: String, confirmation: String) {
        if (!begin()) return
        if (name.trim().split(Regex("\\s+")).size < 2) { invalid("Adını ve soyadını gir."); return }
        if (email.isBlank()) { invalid("E-posta adresini gir."); return }
        if (password.length < 6) { invalid("Şifre en az 6 karakter olmalı."); return }
        if (password != confirmation) { invalid("Şifreler eşleşmiyor."); return }
        auth.createUserWithEmailAndPassword(email.trim(), password).addOnCompleteListener { result ->
            if (!result.isSuccessful) { fail(result.exception); return@addOnCompleteListener }
            val user = result.result?.user
            if (user == null) { fail(null); return@addOnCompleteListener }
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()).addOnCompleteListener { profile ->
                refresh()
                user.sendEmailVerification().addOnCompleteListener { verification ->
                    busy = false
                    isError = !verification.isSuccessful || !profile.isSuccessful
                    if (verification.isSuccessful) verificationSentAt = android.os.SystemClock.elapsedRealtime()
                    message = when {
                        !verification.isSuccessful -> "Hesabın oluşturuldu, ancak doğrulama e-postası gönderilemedi. Tekrar gönder düğmesini kullanabilirsin."
                        !profile.isSuccessful -> "Doğrulama e-postası gönderildi. Adın kaydedilemedi; doğrulama sonrası profilinden kaydedebilirsin."
                        else -> "Hesabın oluşturuldu. Doğrulama bağlantısını e-postana gönderdik. Gelen kutunu ve spam klasörünü kontrol et."
                    }
                }
            }
        }
    }
    fun resetPassword(email: String) {
        if (!begin()) return
        if (email.isBlank()) { invalid("E-posta adresini gir."); return }
        auth.sendPasswordResetEmail(email.trim()).addOnCompleteListener { result ->
            if (result.isSuccessful) {
                busy = false; message = "Bu adres için uygun bir hesap varsa şifre sıfırlama e-postası gönderilir. Gelen kutunu ve spam klasörünü kontrol et."
            } else fail(result.exception)
        }
    }
    fun sendVerification() {
        if (!begin()) return
        val user = auth.currentUser
        if (user == null) { invalid("Önce giriş yapmalısın."); return }
        if (user.isEmailVerified) { refresh(); busy = false; message = "E-posta adresin zaten doğrulanmış."; return }
        val now = android.os.SystemClock.elapsedRealtime()
        if (verificationSentAt > 0 && now - verificationSentAt < 60_000) {
            invalid("Yeni bir e-posta istemeden önce bir dakika bekle."); return
        }
        user.sendEmailVerification().addOnCompleteListener { result ->
            if (result.isSuccessful) {
                verificationSentAt = android.os.SystemClock.elapsedRealtime()
                busy = false; message = "Doğrulama e-postası gönderildi. Gelen kutunu ve spam klasörünü kontrol et."
            } else fail(result.exception)
        }
    }
    fun checkVerification() {
        if (!begin()) return
        val user = auth.currentUser
        if (user == null) { invalid("Önce giriş yapmalısın."); return }
        user.reload().addOnCompleteListener { reload ->
            if (!reload.isSuccessful) { fail(reload.exception); return@addOnCompleteListener }
            if (auth.currentUser?.isEmailVerified != true) {
                refresh(); invalid("E-posta adresin henüz doğrulanmamış. Postadaki bağlantıya tıklayıp yeniden kontrol et."); return@addOnCompleteListener
            }
            user.getIdToken(true).addOnCompleteListener { token ->
                if (token.isSuccessful) { refresh(); busy = false; message = "E-posta adresin doğrulandı. Pusula'ya hoş geldin!" }
                else fail(token.exception)
            }
        }
    }
    fun updateName(name: String) {
        if (!begin()) return
        if (name.trim().split(Regex("\\s+")).size < 2) { invalid("Adını ve soyadını gir."); return }
        val user = auth.currentUser
        if (user == null) { invalid("Önce giriş yapmalısın."); return }
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()).addOnCompleteListener { result ->
            if (result.isSuccessful) { refresh(); busy = false; message = "Profilin güncellendi."; syncProfile() } else fail(result.exception)
        }
    }
    fun signOut() {
        if (busy) return
        auth.signOut(); verificationSentAt = 0L; refresh(); clearMessage()
    }
}
