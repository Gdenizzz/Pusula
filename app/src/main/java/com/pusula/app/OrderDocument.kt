package com.pusula.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.pusula.app.data.Order
import com.pusula.app.data.money
import com.pusula.app.data.orderTime
import com.pusula.app.data.orderTotal
import java.io.OutputStream
import java.util.Locale

internal fun orderReference(id: String) = "PUS-${id.take(8).uppercase(Locale.ROOT)}"

/** An order summary, not a tax invoice or proof of payment. Call from an IO dispatcher. */
internal object OrderDocument {
    fun write(order: Order, output: OutputStream) {
        require(order.lines.isNotEmpty() && order.lines.all { it.quantity > 0 && it.priceKurus >= 0 }) { "Sipariş kalemleri geçersiz." }
        require(orderTotal(order.lines) == order.totalKurus) { "Sipariş toplamı kalemlerle eşleşmiyor. Listeyi yenileyip tekrar dene." }
        val pdf = PdfDocument()
        try { DocumentPages(pdf, order).draw(); pdf.writeTo(output) }
        finally { pdf.close() }
    }

    private class DocumentPages(private val pdf: PdfDocument, private val order: Order) {
        private val green = Color.rgb(35, 86, 63)
        private val ink = Color.rgb(28, 48, 39)
        private val muted = Color.rgb(87, 103, 92)
        private val line = Color.rgb(216, 225, 211)
        private var page: PdfDocument.Page? = null
        private var number = 0
        private var y = 0f
        private val canvas: Canvas get() = checkNotNull(page).canvas
        private val bottom = 744f

        private fun text(value: String, x: Float, baseline: Float, size: Float = 11f, color: Int = ink, bold: Boolean = false, right: Boolean = false, maxWidth: Float? = null) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; textSize = size
                typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
                textAlign = if (right) Paint.Align.RIGHT else Paint.Align.LEFT
            }
            if (maxWidth != null && paint.measureText(value) > maxWidth) paint.textSize *= maxWidth / paint.measureText(value)
            canvas.drawText(value, x, baseline, paint)
        }
        private fun layout(value: String, width: Int, size: Float, bold: Boolean = false): StaticLayout {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink; textSize = size
                typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            }
            return StaticLayout.Builder.obtain(value, 0, value.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).setLineSpacing(2f, 1f).build()
        }
        private fun rule(at: Float) {
            canvas.drawLine(36f, at, 559f, at, Paint().apply { color = line; strokeWidth = .7f })
        }
        private fun finishPage() {
            if (page == null) return
            rule(774f)
            text("Bu belge sipariş özetidir; ödeme alındığı anlamına gelmez.", 36f, 791f, 8.5f, muted)
            text("Pusula · Kamp ekipmanları", 36f, 818f, 9f, muted)
            text("Sayfa $number", 559f, 818f, 9f, muted, right = true)
            pdf.finishPage(checkNotNull(page))
            page = null
        }
        private fun beginPage(first: Boolean = false, table: Boolean = true) {
            finishPage(); number++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, number).create())
            text("Pusula", 36f, 58f, 24f, green, bold = true)
            text("SİPARİŞ BELGESİ", 559f, 47f, 12f, green, bold = true, right = true)
            text(orderReference(order.id), 559f, 65f, 10f, muted, right = true)
            if (first) {
                canvas.drawRoundRect(36f, 82f, 559f, 164f, 10f, 10f, Paint().apply { color = Color.rgb(237, 242, 229) })
                text("Sipariş no", 48f, 103f, 9f, muted)
                text(orderReference(order.id), 48f, 123f, 13f, green, bold = true)
                text("Tarih · Türkiye saati", 238f, 103f, 9f, muted)
                text(if (order.createdAt > 0) orderTime(order.createdAt) else "Tarih bekleniyor", 238f, 123f, 11f)
                text("Durum", 432f, 103f, 9f, muted)
                text(when (order.status) { "approved" -> "Onaylandı"; "rejected" -> "Reddedildi"; "pending" -> "Onay bekliyor"; else -> "Belirtilmemiş" }, 432f, 123f, 10.5f, green, bold = true, maxWidth = 115f)
                text("MAĞAZA: PUSULA", 48f, 147f, 9f, muted)
                text("ALICI", 36f, 187f, 9f, muted, bold = true)
                val recipient = layout(order.customerName.replace(Regex("\\s+"), " ").trim().ifBlank { "Ad soyad belirtilmemiş" }, 523, 12f, true)
                canvas.save(); canvas.translate(36f, 196f); recipient.draw(canvas); canvas.restore()
                y = 216f + recipient.height
            } else y = 91f
            if (table) {
                canvas.drawRoundRect(36f, y, 559f, y + 28f, 4f, 4f, Paint().apply { color = green })
                text("Ürün", 46f, y + 18f, 10f, Color.WHITE, true)
                text("Adet", 330f, y + 18f, 10f, Color.WHITE, true)
                text("Birim fiyat", 440f, y + 18f, 10f, Color.WHITE, true, right = true)
                text("Tutar", 549f, y + 18f, 10f, Color.WHITE, true, right = true)
                y += 28f
            }
        }
        fun draw() {
            beginPage(first = true)
            order.lines.forEachIndexed { index, item ->
                val name = layout(item.name.ifBlank { "İsimsiz ürün" }, 264, 11f)
                var nextLine = 0
                while (nextLine < name.lineCount) {
                    if (bottom - y < 44f) beginPage()
                    val start = name.getLineTop(nextLine)
                    var endLine = nextLine
                    while (endLine + 1 < name.lineCount && name.getLineBottom(endLine + 1) - start <= bottom - y - 20f) endLine++
                    val height = (name.getLineBottom(endLine) - start).toFloat()
                    val rowHeight = maxOf(44f, height + 20f)
                    if (index % 2 == 0) canvas.drawRect(36f, y, 559f, y + rowHeight, Paint().apply { color = Color.rgb(248, 249, 245) })
                    canvas.save()
                    canvas.clipRect(46f, y + 10f, 310f, y + 10f + height)
                    canvas.translate(46f, y + 10f - start); name.draw(canvas); canvas.restore()
                    if (nextLine == 0) {
                        text(item.quantity.toString(), 343f, y + 24f, 10.5f)
                        text(money(item.priceKurus), 440f, y + 24f, 10.5f, right = true, maxWidth = 84f)
                        text(money(Math.multiplyExact(item.priceKurus, item.quantity.toLong())), 549f, y + 24f, 10.5f, right = true, maxWidth = 100f)
                    }
                    y += rowHeight; rule(y)
                    nextLine = endLine + 1
                    if (nextLine < name.lineCount) beginPage()
                }
            }
            if (bottom - y < 104f) beginPage(table = false)
            y += 20f
            canvas.drawRoundRect(310f, y, 559f, y + 54f, 8f, 8f, Paint().apply { color = Color.rgb(237, 242, 229) })
            text("TOPLAM", 326f, y + 22f, 10f, green, true)
            text(money(order.totalKurus), 543f, y + 41f, 17f, green, true, right = true, maxWidth = 214f)
            y += 78f
            text("Sipariş durumu ve ürün tutarları belge oluşturulduğu andaki kayıttan alınmıştır.", 36f, y, 9f, muted, maxWidth = 523f)
            finishPage()
        }
    }
}
