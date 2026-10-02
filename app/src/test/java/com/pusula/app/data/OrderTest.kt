package com.pusula.app.data
import org.junit.Assert.*
import org.junit.Test
class OrderTest {
 @Test fun totalUsesIntegerKurus() { val lines = orderLines(mapOf("tent" to 2, "cup" to 1), DemoCatalog.products); assertEquals(734700L, orderTotal(lines)) }
 @Test fun rejectsMissingProducts() { assertThrows(Exception::class.java) { orderLines(mapOf("missing" to 1), DemoCatalog.products) } }
 @Test fun rejectsOutOfStockAndNonpositiveQuantities() { listOf(0, -1, 99).forEach { q -> assertThrows(IllegalArgumentException::class.java) { orderLines(mapOf("tent" to q), DemoCatalog.products) } } }
 @Test fun rejectsHiddenProducts() { assertThrows(IllegalArgumentException::class.java) { orderLines(mapOf("tent" to 1), DemoCatalog.products.map { it.copy(isOnSale = false) }) } }
 @Test fun rejectsEmptyOrders() { assertThrows(IllegalArgumentException::class.java) { orderLines(emptyMap(), DemoCatalog.products) } }
 @Test fun acceptsAllTwentyProducts() { assertEquals(20, orderLines(DemoCatalog.products.associate { it.id to 1 }, DemoCatalog.products).size) }
 @Test fun approvalDeductsExactQuantities() { val lines = orderLines(mapOf("tent" to 2, "cup" to 3), DemoCatalog.products); assertEquals(mapOf("tent" to 6, "cup" to 22), approvedStocks(lines, DemoCatalog.products, orderTotal(lines))) }
 @Test fun approvalRejectsConcurrentStockLoss() { val lines = orderLines(mapOf("tent" to 8), DemoCatalog.products); assertThrows(IllegalArgumentException::class.java) { approvedStocks(lines, DemoCatalog.products.map { if (it.id == "tent") it.copy(stock = 7) else it }, orderTotal(lines)) } }
 @Test fun approvalRejectsDuplicateLinesAndForgedTotal() { val lines = orderLines(mapOf("tent" to 1), DemoCatalog.products); assertThrows(IllegalArgumentException::class.java) { approvedStocks(lines + lines, DemoCatalog.products, orderTotal(lines + lines)) }; assertThrows(IllegalArgumentException::class.java) { approvedStocks(lines, DemoCatalog.products, 1L) } }
 @Test fun approvalRejectsChangedPrice() { val lines = orderLines(mapOf("tent" to 1), DemoCatalog.products); assertThrows(IllegalArgumentException::class.java) { approvedStocks(lines, DemoCatalog.products.map { it.copy(priceKurus = it.priceKurus + 1) }, orderTotal(lines)) } }
}
