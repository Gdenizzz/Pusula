package com.pusula.app.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class OrderTimeTest {
    @Test fun showsTurkeyTimeRegardlessOfDeviceTimezone() {
        val previous = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            assertEquals("01.10.2026 15:30", orderTime(Instant.parse("2026-10-01T12:30:00Z").toEpochMilli()))
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Honolulu"))
            assertEquals("01.10.2026 15:30", orderTime(Instant.parse("2026-10-01T12:30:00Z").toEpochMilli()))
        } finally { TimeZone.setDefault(previous) }
    }
    @Test fun handlesDateRollover() {
        assertEquals("02.10.2026 01:15", orderTime(Instant.parse("2026-10-01T22:15:00Z").toEpochMilli()))
    }
}
