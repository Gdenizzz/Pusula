package com.pusula.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CartRestoreTest {
    @Test fun removesUnknownAndNonPositiveItems() {
        assertEquals(mapOf("cup" to 2), sanitizeCart(mapOf("deleted" to 3, "tent" to -1, "mat" to 0, "cup" to 2)))
    }
    @Test fun restoredCartRespectsCurrentStock() {
        assertEquals(mapOf("tent" to 8), sanitizeCart(mapOf("tent" to 999)))
    }
}
