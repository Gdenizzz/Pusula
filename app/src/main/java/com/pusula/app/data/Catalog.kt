package com.pusula.app.data

data class Product(val id: String, val name: String, val category: String, val priceKurus: Long, val stock: Int, val description: String, val symbol: String, val isOnSale: Boolean = true)
data class Campsite(val name: String, val city: String, val description: String, val facilities: String)

object DemoCatalog {
    val products = listOf(
        Product("tent", "İki Kişilik Çadır", "Barınma", 349900, 8, "Çift katmanlı, hafif ve kolay kurulabilen kamp çadırı.", "⛺"),
        Product("bag", "Uyku Tulumu", "Barınma", 179900, 12, "Serin geceler için kompakt uyku tulumu.", "☾"),
        Product("mat", "Kamp Matı", "Barınma", 64900, 20, "Zeminden yalıtım sağlayan hafif mat.", "▤"),
        Product("stove", "Taşınabilir Ocak", "Mutfak", 129900, 7, "Açık havada yemek hazırlamak için kompakt ocak.", "♨"),
        Product("cup", "Çelik Kamp Kupası", "Mutfak", 34900, 25, "Dayanıklı paslanmaz çelik kupa.", "☕"),
        Product("bottle", "Termos", "Mutfak", 89900, 14, "Yürüyüşlerde içecek taşımak için 750 ml termos.", "◉"),
        Product("lamp", "Kamp Feneri", "Ekipman", 74900, 16, "Çadır içi ve kamp çevresi için taşınabilir aydınlatma.", "☼"),
        Product("pack", "Yürüyüş Çantası", "Ekipman", 219900, 9, "Ayarlanabilir askılı, 40 litre sırt çantası.", "▣"),
        Product("chair", "Katlanır Sandalye", "Ekipman", 109900, 11, "Taşıma çantasıyla katlanabilir kamp sandalyesi.", "⑁"),
        Product("compass", "Pusula", "Ekipman", 44900, 18, "Doğada yön bulmak için mekanik pusula.", "✥")
    )
    // These entries are demonstration content, not verified camping recommendations.
    val campsites = listOf(
        Campsite("Orman Kampı", "Bolu", "Ağaçların arasında sakin bir hafta sonu fikri.", "Örnek olanaklar: yürüyüş rotası, piknik alanı"),
        Campsite("Göl Kenarı", "Sakarya", "Göl manzarasıyla doğada vakit geçirmek için örnek alan.", "Örnek olanaklar: manzara noktası, dinlenme alanı"),
        Campsite("Sahil Kampı", "Kocaeli", "Deniz kıyısında bir kamp deneyimi için örnek alan.", "Örnek olanaklar: sahil yürüyüşü")
    )
}

fun money(kurus: Long): String = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.forLanguageTag("tr-TR")).format(kurus / 100.0)

fun cartTotal(cart: Map<String, Int>, products: List<Product> = DemoCatalog.products): Long = cart.entries.sumOf { (id, quantity) ->
    require(quantity >= 0) { "Adet negatif olamaz" }
    (products.firstOrNull { it.id == id }?.priceKurus ?: 0L) * quantity
}

/** Discard removed products and invalid counts; clamp restored quantities to current stock. */
fun sanitizeCart(saved: Map<String, Int>, products: List<Product> = DemoCatalog.products): Map<String, Int> = products.mapNotNull { product ->
    val count = (saved[product.id] ?: 0).coerceIn(0, product.stock)
    if (count > 0) product.id to count else null
}.toMap()

/** Invalid cloud records must not crash the UI or produce negative prices/stock. */
fun productFromMap(id: String, fields: Map<String, Any>, includeHidden: Boolean = false): Product? {
    val name = (fields["name"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val category = (fields["category"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val description = fields["description"] as? String ?: return null
    val price = fields["priceKurus"] as? Long ?: return null
    val stock = fields["stock"] as? Long ?: return null
    if (price !in 0..100_000_000L || stock !in 0..1_000_000L) return null
    val onSale = fields["isOnSale"] as? Boolean ?: return null
    if (!onSale && !includeHidden) return null
    return Product(id, name, category, price, stock.toInt(), description, fields["symbol"] as? String ?: "⛺", onSale)
}

/** Accept Turkish decimal commas without treating separators as thousands grouping. */
fun parsePriceKurus(text: String): Long? {
    val value = text.trim()
    if (!Regex("[0-9]+([,.][0-9]{1,2})?").matches(value)) return null
    return runCatching {
        java.math.BigDecimal(value.replace(',', '.')).movePointRight(2).longValueExact()
    }.getOrNull()?.takeIf { it in 0..100_000_000L }
}

fun parseStock(text: String): Int? = text.trim().takeIf { Regex("[0-9]+").matches(it) }
    ?.toIntOrNull()?.takeIf { it in 0..1_000_000 }
