package com.pusula.app.updates

import java.net.URI

internal const val UPDATE_ORIGIN = "https://pusula-hesap-servisi.onrender.com"
internal const val UPDATE_DOWNLOAD = "$UPDATE_ORIGIN/downloads/pusula.apk"
internal data class UpdateManifest(
    val packageName: String, val versionCode: Long, val versionName: String,
    val minSdk: Int, val downloadUrl: String, val sha256: String,
    val signingCertificateSha256: String, val sizeBytes: Long, val notes: List<String>
)
internal enum class UpdateDecision { CURRENT, AVAILABLE, UNSUPPORTED_ANDROID, INCOMPATIBLE_SIGNATURE }

internal fun validateUpdate(update: UpdateManifest): UpdateManifest {
    require(update.packageName == "com.pusula.app") { "Güncelleme farklı bir uygulamaya ait." }
    require(update.versionCode > 0 && update.versionName.matches(Regex("[A-Za-z0-9.\\-]{1,32}")))
    require(update.minSdk in 26..100 && update.sizeBytes in 1..134_217_728)
    require(update.sha256.matches(Regex("[a-f0-9]{64}")))
    require(update.signingCertificateSha256.matches(Regex("[a-f0-9]{64}")))
    val url = URI(update.downloadUrl)
    require(update.downloadUrl == UPDATE_DOWNLOAD && url.scheme == "https" && url.userInfo == null && url.query == null && url.fragment == null) { "Güvenilir olmayan güncelleme bağlantısı." }
    require(update.notes.size <= 6 && update.notes.all { it.length <= 240 })
    return update
}

internal fun updateDecision(update: UpdateManifest, installedCode: Long, sdk: Int, certificate: String): UpdateDecision {
    validateUpdate(update)
    if (update.versionCode <= installedCode) return UpdateDecision.CURRENT
    if (sdk < update.minSdk) return UpdateDecision.UNSUPPORTED_ANDROID
    if (!update.signingCertificateSha256.equals(certificate, true)) return UpdateDecision.INCOMPATIBLE_SIGNATURE
    return UpdateDecision.AVAILABLE
}
