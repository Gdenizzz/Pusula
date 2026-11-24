package com.pusula.app

import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.LocalPreferences
import org.junit.Assert.*
import org.junit.Test

class LocalAccountDeletionInstrumentedTest {
    @Test fun deletingOneAccountsLocalDataPreservesOtherAccountsAndTheme() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val a = LocalPreferences(context, "deletion-test-a")
        val b = LocalPreferences(context, "deletion-test-b")
        val themeBefore = a.loadDarkTheme()
        try {
            a.saveProductFavorites(setOf("tent")); a.saveCart(mapOf("tent" to 2)); a.saveFavorites(setOf("camp-a")); a.saveReadOrderNotifications(setOf("order-a"))
            b.saveProductFavorites(setOf("cup")); b.saveCart(mapOf("cup" to 1)); b.saveFavorites(setOf("camp-b"))
            a.clearAccount()
            assertTrue(a.loadProductFavorites().isEmpty()); assertEquals(setOf("cup"), b.loadProductFavorites())
            assertTrue(a.loadCart().isEmpty()); assertTrue(a.loadFavorites().isEmpty()); assertTrue(a.loadReadOrderNotifications().isEmpty())
            assertEquals(mapOf("cup" to 1), b.loadCart()); assertEquals(setOf("camp-b"), b.loadFavorites())
            assertEquals(themeBefore, a.loadDarkTheme())
        } finally { a.clearAccount(); b.clearAccount() }
    }
}
