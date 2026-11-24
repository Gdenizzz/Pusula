package com.pusula.app.updates

import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class DirectUpdateFlowInstrumentedTest {
    private val certificate = "a".repeat(64)
    private val available = UpdateManifest("com.pusula.app", 6, "1.0.4", 26, UPDATE_DOWNLOAD, "b".repeat(64), certificate, 12000000, listOf("İyileştirmeler"))
    @Test fun dialogCanBeDismissedAndManualCheckOffersItAgain() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val vm = AppUpdateViewModel(AppUpdateRepository { available }, 5, 35, certificate)
            val store = ViewModelStore().apply { put("update", vm) }
            try {
                assertTrue(vm.state.value.showPrompt); assertEquals(UpdateDecision.AVAILABLE, vm.state.value.decision)
                vm.dismiss(); assertFalse(vm.state.value.showPrompt)
                vm.check(); assertTrue(vm.state.value.showPrompt); assertTrue(vm.state.value.checkedByUser)
            } finally { store.clear() }
        }
    }
    @Test fun failedAutomaticCheckIsSilentAndManualFailureIsRetryable() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            var offline = true
            val vm = AppUpdateViewModel(AppUpdateRepository { if (offline) error("offline") else available }, 5, 35, certificate)
            val store = ViewModelStore().apply { put("update", vm) }
            try {
                assertFalse(vm.state.value.checking); assertNull(vm.state.value.error); assertFalse(vm.state.value.showPrompt)
                vm.check(); assertNotNull(vm.state.value.error); assertFalse(vm.state.value.checking)
                offline = false; vm.check(); assertNull(vm.state.value.error); assertTrue(vm.state.value.showPrompt)
            } finally { store.clear() }
        }
    }
    @Test fun parserRejectsUnexpectedSchemasAndUntrustedLinks() {
        val json = """{"schemaVersion":1,"packageName":"com.pusula.app","versionCode":6,"versionName":"1.0.4","minSdk":26,"downloadUrl":"$UPDATE_DOWNLOAD","sha256":"${"b".repeat(64)}","signingCertificateSha256":"$certificate","sizeBytes":12000000,"releaseNotes":["İyileştirmeler"]}"""
        assertEquals(available, parseUpdateManifest(json))
        assertTrue(runCatching { parseUpdateManifest(json.replace("schemaVersion\":1", "schemaVersion\":2")) }.isFailure)
        assertTrue(runCatching { parseUpdateManifest(json.replace(UPDATE_DOWNLOAD, "https://evil.example/app.apk")) }.isFailure)
    }
    @Test fun liveFeedMatchesTheSignedDirectInstallation(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveAppUpdate") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val latest = HttpAppUpdateRepository().latest()
        assertEquals(context.packageName, latest.packageName)
        assertEquals(UpdateDecision.CURRENT, updateDecision(latest, com.pusula.app.BuildConfig.VERSION_CODE.toLong(), android.os.Build.VERSION.SDK_INT, installedSigningCertificate(context)))
        assertEquals(latest.signingCertificateSha256, installedSigningCertificate(context))
    }
}
