package com.pusula.app.data
import org.junit.Assert.*
import org.junit.Test
class PhotoUrlTest {
 @Test fun acceptsHttpsWithQuery() { assertEquals("https://example.com/tent.jpg?w=600", photoUrl(" https://example.com/tent.jpg?w=600 ")) }
 @Test fun rejectsMalformedOrUnsafeSchemes() { listOf("", "http://example.com/tent.jpg", "file:///tmp/photo", "https://", "https://user:password@example.com/x", "https://example.com/x#fragment").forEach { assertNull(photoUrl(it)) } }
 @Test fun readsOnlyValidCloudPhotoUrls() { val fields = mapOf<String, Any>("name" to "Çadır", "category" to "Barınma", "description" to "Açıklama", "priceKurus" to 100L, "stock" to 1L, "isOnSale" to true, "imageUrls" to listOf("http://invalid.test/a", "https://example.com/tent.jpg", 5)); assertEquals(listOf("https://example.com/tent.jpg"), productFromMap("tent", fields)!!.imageUrls) }
}
