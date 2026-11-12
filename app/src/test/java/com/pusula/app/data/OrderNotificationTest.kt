package com.pusula.app.data

import org.junit.Assert.*
import org.junit.Test

class OrderNotificationTest {
    private val first = Order("first", "customer-a", "A", "pending", emptyList(), 100, 1000)
    private val second = Order("second", "customer-b", "B", "approved", emptyList(), 200, 2000)

    @Test fun notificationDestinationShowsOnlyTheRequestedOrder() {
        assertEquals(listOf(second), visibleOrders(listOf(first, second), "admin", true, "second"))
    }
    @Test fun missingNotificationDestinationDoesNotFallBackToAllOrders() {
        assertTrue(visibleOrders(listOf(first, second), "admin", true, "deleted-order").isEmpty())
    }
    @Test fun notificationIdCannotExposeAnotherCustomersOrder() {
        assertTrue(visibleOrders(listOf(first, second), "customer-a", false, "second").isEmpty())
        assertEquals(listOf(first), visibleOrders(listOf(first, second), "customer-a", false, "first"))
    }
    @Test fun normalOrderListsKeepTheirExistingAccessScope() {
        assertEquals(listOf(first, second), visibleOrders(listOf(first, second), "admin", true))
        assertEquals(listOf(first), visibleOrders(listOf(first, second), "customer-a", false))
    }
}
