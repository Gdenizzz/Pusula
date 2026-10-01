package com.pusula.app.data
import org.junit.Assert.*
import org.junit.Test
class OrderTest {
 @Test fun totalUsesIntegerKurus() { val lines = orderLines(mapOf("tent" to 2, "cup" to 1), DemoCatalog.products); assertEquals(734700L, orderTotal(lines)) }
 @Test fun rejectsMissingProducts() { assertThrows(Exception::class.java) { orderLines(mapOf("missing" to 1), DemoCatalog.products) } }
 @Test fun rejectsOutOfStockAndNonpositiveQuantities() { listOf(0, -1, 99).forEach { q -> assertThrows(IllegalArgumentException::class.java) { orderLines(mapOf("tent" to q), DemoCatalog.products) } } }
 @Test fun rejectsHiddenProducts() { assertThrows(IllegalArgumentException::class.java) { orderLines(mapOf("tent" to 1), DemoCatalog.products.map { it.copy(isOnSale = false) }) } }
 @Test fun rejectsEmptyOrOversizedOrders() { assertThrows(IllegalArgumentException::class.java) { orderLines(emptyMap(), DemoCatalog.products) }; assertThrows(IllegalArgumentException::class.java) { orderLines(DemoCatalog.products.take(6).associate { it.id to 1 }, DemoCatalog.products) } }
}
