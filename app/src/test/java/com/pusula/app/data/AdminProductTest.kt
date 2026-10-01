package com.pusula.app.data

import org.junit.Assert.*
import org.junit.Test

class AdminProductTest {
    @Test fun convertsDecimalCommaWithoutRoundingMoney() {
        assertEquals(34990L, parsePriceKurus("349,90"))
        assertEquals(105L, parsePriceKurus("1.05"))
        assertEquals(100L, parsePriceKurus("1"))
    }
    @Test fun rejectsAmbiguousPricesAndOutOfRangeStock() {
        assertNull(parsePriceKurus("1.000,50"))
        assertNull(parsePriceKurus("1,999"))
        assertNull(parsePriceKurus("-1"))
        assertNull(parsePriceKurus("1000001"))
        assertNull(parseStock("-1"))
        assertNull(parseStock("1.5"))
        assertNull(parseStock("1000001"))
    }
    @Test fun hiddenProductIsVisibleOnlyInAdminMapping() {
        val fields = mapOf<String, Any>("name" to "Çadır", "category" to "Barınma", "description" to "Test", "priceKurus" to 300L, "stock" to 2L, "isOnSale" to false)
        assertNull(productFromMap("tent", fields))
        assertEquals(false, productFromMap("tent", fields, includeHidden = true)?.isOnSale)
    }
}
