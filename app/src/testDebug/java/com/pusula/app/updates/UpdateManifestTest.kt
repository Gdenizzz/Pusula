package com.pusula.app.updates

import org.junit.Assert.*
import org.junit.Test

class UpdateManifestTest {
    private val certificate = "a".repeat(64)
    private val manifest = UpdateManifest("com.pusula.app", 6, "1.0.4", 26, UPDATE_DOWNLOAD, "b".repeat(64), certificate, 12000000, listOf("İyileştirmeler"))
    @Test fun aHigherCompatibleVersionIsAvailable() { assertEquals(UpdateDecision.AVAILABLE, updateDecision(manifest, 5, 35, certificate)) }
    @Test fun equalVersionsNeverTriggerReinstallation() { assertEquals(UpdateDecision.CURRENT, updateDecision(manifest, 6, 35, certificate)) }
    @Test fun olderVersionsNeverTriggerDowngrades() { assertEquals(UpdateDecision.CURRENT, updateDecision(manifest, 7, 35, certificate)) }
    @Test fun incompatibleAndroidDoesNotOfferInstallation() { assertEquals(UpdateDecision.UNSUPPORTED_ANDROID, updateDecision(manifest.copy(minSdk = 36), 5, 35, certificate)) }
    @Test fun incompatibleSigningCertificateDoesNotOfferInstallation() { assertEquals(UpdateDecision.INCOMPATIBLE_SIGNATURE, updateDecision(manifest, 5, 35, "c".repeat(64))) }
    @Test(expected = IllegalArgumentException::class) fun anotherPackageIsRejected() { validateUpdate(manifest.copy(packageName = "com.other.app")) }
    @Test fun externalAndDowngradedDownloadUrlsAreRejected() {
        listOf("http://pusula-hesap-servisi.onrender.com/downloads/pusula.apk", "https://evil.example/pusula.apk", "$UPDATE_DOWNLOAD?token=x", "$UPDATE_DOWNLOAD#x").forEach {
            assertTrue(runCatching { validateUpdate(manifest.copy(downloadUrl = it)) }.isFailure)
        }
    }
    @Test fun malformedHashesAndSizesAreRejected() {
        listOf(manifest.copy(sha256 = "invalid"), manifest.copy(signingCertificateSha256 = ""), manifest.copy(sizeBytes = 0), manifest.copy(sizeBytes = 134217729)).forEach {
            assertTrue(runCatching { validateUpdate(it) }.isFailure)
        }
    }
    @Test fun unboundedMetadataIsRejected() {
        listOf(manifest.copy(versionCode = 0), manifest.copy(versionName = "<script>"), manifest.copy(notes = List(7) { "x" }), manifest.copy(notes = listOf("x".repeat(241)))).forEach {
            assertTrue(runCatching { validateUpdate(it) }.isFailure)
        }
    }
}
