package com.pusula.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CartTest {
    @Test fun emptyCartCostsZero() { assertEquals(0L, cartTotal(emptyMap())) }
    @Test fun totalUsesQuantityAndKurus() {
        assertEquals(419700L, cartTotal(mapOf("tent" to 1, "cup" to 2)))
    }
    @Test(expected = IllegalArgumentException::class)
    fun negativeQuantityIsRejected() { cartTotal(mapOf("tent" to -1)) }
}
