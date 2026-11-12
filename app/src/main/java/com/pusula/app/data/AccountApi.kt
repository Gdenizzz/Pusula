package com.pusula.app.data

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.pusula.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { if (continuation.isActive) continuation.resume(it) }
    addOnFailureListener { if (continuation.isActive) continuation.resumeWithException(it) }
    addOnCanceledListener { continuation.cancel() }
}

internal object AccountApi {
    suspend fun request(method: String, path: String, body: JSONObject? = null, user: FirebaseUser? = FirebaseAuth.getInstance().currentUser): JSONObject {
        val current = user ?: error("Önce giriş yapmalısın.")
        val base = BuildConfig.ACCOUNT_API_URL.trimEnd('/')
        require(base.isNotEmpty()) { "Hesap yönetim servisi yapılandırılmamış." }
        val uri = URI(base)
        require(uri.scheme == "https" || (BuildConfig.DEBUG && uri.scheme == "http" && uri.host in setOf("10.0.2.2", "127.0.0.1", "localhost"))) { "Hesap servisi için güvenli bir bağlantı gerekiyor." }
        val token = current.getIdToken(false).awaitResult().token ?: error("Oturum yenilenemedi. Yeniden giriş yap.")
        check(FirebaseAuth.getInstance().currentUser?.uid == current.uid) { "Hesap değişti. Yeniden dene." }
        return withContext(Dispatchers.IO) {
            val connection = URL(base + path).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = method
                // Free hosting may need time to wake up. Mutations are never retried automatically.
                connection.connectTimeout = 10_000; connection.readTimeout = 90_000
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.setRequestProperty("Accept", "application/json")
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val bytes = stream?.use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        check(output.size() + count <= 512 * 1024) { "Sunucu yanıtı çok büyük." }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                }
                val result = runCatching { JSONObject(bytes?.toString(Charsets.UTF_8).orEmpty()) }.getOrElse { error("Sunucu yanıtı okunamadı.") }
                if (status !in 200..299) error(result.optString("message", "İşlem tamamlanamadı."))
                result
            } catch (e: java.io.IOException) {
                throw IllegalStateException("Hesap servisine ulaşılamadı. İnternet bağlantını kontrol et. İşlem sonucunu listeyi yenileyerek kontrol edebilirsin.", e)
            } finally { connection.disconnect() }
        }
    }
}
