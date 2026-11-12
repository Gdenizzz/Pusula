package com.pusula.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyPrecisionTest {
    @Test fun amountsKeepEveryKurusWithoutDoubleRounding() {
        assertEquals("₺0,01", money(1))
        assertEquals("₺92.233.720.368.547.758,07", money(Long.MAX_VALUE))
    }
}
