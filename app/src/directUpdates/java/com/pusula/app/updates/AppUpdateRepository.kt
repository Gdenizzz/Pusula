package com.pusula.app.updates

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal fun interface AppUpdateRepository { suspend fun latest(): UpdateManifest }

internal class HttpAppUpdateRepository : AppUpdateRepository {
    override suspend fun latest(): UpdateManifest = withContext(Dispatchers.IO) {
        val connection = URL("$UPDATE_ORIGIN/v1/app-update").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 60_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Cache-Control", "no-cache")
            check(connection.responseCode == 200) { "Güncelleme servisine şu anda ulaşılamıyor." }
            val bytes = connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream(); val buffer = ByteArray(2048)
                while (true) {
                    val count = input.read(buffer); if (count < 0) break
                    check(output.size() + count <= 16_384) { "Geçersiz güncelleme yanıtı." }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            parseUpdateManifest(bytes.toString(Charsets.UTF_8))
        } finally { connection.disconnect() }
    }
}

internal fun parseUpdateManifest(text: String): UpdateManifest {
    val json = JSONObject(text)
    require(json.getInt("schemaVersion") == 1)
    val notes = json.getJSONArray("releaseNotes")
    return validateUpdate(UpdateManifest(json.getString("packageName"), json.getLong("versionCode"),
        json.getString("versionName"), json.getInt("minSdk"), json.getString("downloadUrl"),
        json.getString("sha256"), json.getString("signingCertificateSha256"), json.getLong("sizeBytes"),
        (0 until notes.length()).map { notes.getString(it) }))
}
