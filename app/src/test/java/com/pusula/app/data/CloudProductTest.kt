package com.pusula.app.data

import org.junit.Assert.*
import org.junit.Test

class CloudProductTest {
    private fun record(): Map<String, Any> = mapOf("name" to "Yeni çadır", "category" to "Barınma", "description" to "Test", "priceKurus" to 50000L, "stock" to 3L, "isOnSale" to true)
    @Test fun parsesCloudProductWithUnknownId() { assertEquals("new-id", productFromMap("new-id", record())?.id) }
    @Test fun rejectsNegativeStockAndNonIntegerPrices() {
        assertNull(productFromMap("x", record() + ("stock" to -1L)))
        assertNull(productFromMap("x", record() + ("priceKurus" to 4.5)))
    }
    @Test fun rejectsMissingFieldsAndHiddenProducts() {
        assertNull(productFromMap("x", record() - "name"))
        assertNull(productFromMap("x", record() + ("isOnSale" to false)))
    }
    @Test fun cartUsesCloudPricesAndStockInsteadOfDemoValues() {
        val products = listOf(productFromMap("new-id", record())!!)
        assertEquals(100000L, cartTotal(mapOf("new-id" to 2), products))
        assertEquals(mapOf("new-id" to 3), sanitizeCart(mapOf("new-id" to 9, "tent" to 1), products))
    }
}
