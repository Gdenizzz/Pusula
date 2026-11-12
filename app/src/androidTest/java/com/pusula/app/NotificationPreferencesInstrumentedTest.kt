package com.pusula.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.LocalPreferences
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class NotificationPreferencesInstrumentedTest {
    @Test fun readNotificationsStayAccountSpecificAndSurviveReload() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val firstUid = "notification-test-${UUID.randomUUID()}"
        val secondUid = "notification-test-${UUID.randomUUID()}"
        try {
            LocalPreferences(context, firstUid).saveReadOrderNotifications(setOf("order-a"))
            assertEquals(setOf("order-a"), LocalPreferences(context, firstUid).loadReadOrderNotifications())
            assertTrue(LocalPreferences(context, secondUid).loadReadOrderNotifications().isEmpty())
            LocalPreferences(context, secondUid).saveReadOrderNotifications(setOf("order-b"))
            assertEquals(setOf("order-a"), LocalPreferences(context, firstUid).loadReadOrderNotifications())
        } finally {
            context.getSharedPreferences("pusula_preferences", 0).edit()
                .remove("admin_order_read_$firstUid").remove("admin_order_read_$secondUid").commit()
        }
    }
}
