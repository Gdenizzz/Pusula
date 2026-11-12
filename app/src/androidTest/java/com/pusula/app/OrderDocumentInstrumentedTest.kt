package com.pusula.app

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pusula.app.data.Order
import com.pusula.app.data.OrderLine
import com.pusula.app.data.orderTotal
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class OrderDocumentInstrumentedTest {
    private fun sample(): Order {
        val names = listOf("İki Kişilik Çadır", "Şişme Kamp Yastığı", "Çelik Kamp Kupası", "İlk Yardım Çantası", "Katlanır Çatal Kaşık", "Kamp Feneri")
        val rows = (1..60).map { i -> OrderLine("item-$i", "${names[(i - 1) % names.size]} · Ürün $i", i % 4 + 1, 49900L + i * 125L) }
        return Order("ornekbelge123456789", "sample-user", "Örnek Müşteri\nŞule Çınar", "approved", rows, orderTotal(rows), Instant.parse("2026-11-12T09:30:00Z").toEpochMilli())
    }
    @Test fun exportPaginatedDocumentWithTurkishNames() {
        val file = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "order-document-qa.pdf")
        file.outputStream().use { OrderDocument.write(sample(), it) }
        assertTrue(file.length() > 1000)
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { pdf ->
                assertTrue("Expected multiple pages", pdf.pageCount >= 4)
                pdf.openPage(pdf.pageCount - 1).use { page -> assertEquals(595, page.width); assertEquals(842, page.height) }
                android.util.Log.i("PusulaDocumentTest", "pages=${pdf.pageCount} bytes=${file.length()}")
            }
        }
    }
    @Test fun inconsistentOrderCannotProduceADocument() {
        val output = ByteArrayOutputStream()
        val order = sample()
        try { OrderDocument.write(order.copy(totalKurus = order.totalKurus + 1), output); fail("Inconsistent total was accepted") }
        catch (_: IllegalArgumentException) { assertEquals(0, output.size()) }
    }
}
