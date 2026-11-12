package com.pusula.app.data

data class Product(val id: String, val name: String, val category: String, val priceKurus: Long, val stock: Int, val description: String, val symbol: String, val isOnSale: Boolean = true, val imageUrls: List<String> = emptyList())
data class Campsite(val name: String, val city: String, val description: String, val facilities: String, val sourceUrl: String, val mapQuery: String, val category: String, val recommendation: String, val id: String = name, val latitude: Double? = null, val longitude: Double? = null)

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
        Product("compass", "Pusula", "Ekipman", 44900, 18, "Doğada yön bulmak için mekanik pusula.", "✥"),
        Product("headlamp", "Kafa Lambası", "Ekipman", 59900, 18, "Ellerini serbest bırakan ayarlanabilir yürüyüş lambası.", "☼"),
        Product("table", "Katlanır Kamp Masası", "Ekipman", 159900, 10, "Kamp mutfağı için kolay taşınan katlanır masa.", "▤"),
        Product("poles", "Yürüyüş Batonları", "Ekipman", 119900, 15, "Yürüyüş için ayarlanabilir iki baton.", "⑁"),
        Product("raincoat", "Yağmurluk", "Ekipman", 79900, 22, "Yağmurlu yürüyüşlerde kullanılabilen hafif yağmurluk.", "☂"),
        Product("firstaid", "İlk Yardım Çantası", "Ekipman", 49900, 25, "Temel ilk yardım malzemelerini taşımak için kompakt çanta.", "+"),
        Product("cookset", "Kamp Tencere Seti", "Mutfak", 99900, 14, "Dış mekân yemek hazırlığı için iç içe geçen kaplar.", "♨"),
        Product("cutlery", "Katlanır Çatal Kaşık", "Mutfak", 24900, 30, "Çantada az yer kaplayan kamp yemek takımı.", "☕"),
        Product("cooler", "Soğutucu Çanta", "Mutfak", 89900, 16, "Yiyecek ve içecekleri taşımak için yalıtımlı çanta.", "▣"),
        Product("pillow", "Şişme Kamp Yastığı", "Barınma", 34900, 24, "Kamp geceleri için kompakt şişme yastık.", "☾"),
        Product("tarp", "Kamp Tentesi", "Barınma", 129900, 12, "Kamp alanında gölgelik kurmak için taşınabilir tente.", "⛺")
    )
    // Curated suggestions from provincial tourism authorities, not user ratings.
    private const val IZMIR = "https://izmir.ktb.gov.tr/TR-318170/kamp-alanlari.html"
    private const val TEKIRDAG = "https://tekirdag.ktb.gov.tr/TR-75786/kamping-ve-plajlar.html"
    private const val ARTVIN = "https://artvin.ktb.gov.tr/tr-55902/kamp-ve-karavan-turizmi.html"
    val campsites = listOf(
        Campsite("Çınarsuyu Tabiat Parkı", "Ordu", "Ünye çevresinde kamp, karavan ve plaj olanakları bulunan bir alan.", "Kamp ve karavan alanı; duş, WC, piknik ve yiyecek-içecek olanakları.", "https://ordu.ktb.gov.tr/TR-130418/cinarsuyu-tabiat-parki-cinarsuyu-kamping-ve-mesire-alan-.html", "Çınarsuyu Tabiat Parkı Ünye Ordu", "Deniz · Orman", "Deniz ve kampı aynı gezide birleştirmek isteyenler için seçkimizde."),
        Campsite("Çamlıkoy (Kastro)", "Tekirdağ", "Saray ilçesinin Karadeniz kıyısındaki kamp seçeneği.", "Resmî kaynakta çadır kamp alanı olarak listeleniyor.", TEKIRDAG, "Çamlıkoy Tabiat Parkı Saray Tekirdağ", "Deniz · Orman", "Sahil ve doğa rotası arayanlar için bir seçenek."),
        Campsite("Uçmakdere Kamping", "Tekirdağ", "Şarköy çevresindeki Uçmakdere'de kamp seçeneği.", "Resmî kaynakta çadır kamp alanı olarak listeleniyor.", TEKIRDAG, "Uçmakdere Kamping Şarköy Tekirdağ", "Doğa", "Trakya gezisine kamp molası eklemek isteyenler için."),
        Campsite("Bağtur Kamping", "Tekirdağ", "Kumbağ sahilinde listelenen kamp tesisi.", "Kaynakta WC, duş, otopark ve yeme-içme olanakları belirtiliyor.", TEKIRDAG, "Bağtur Kamping Kumbağ Tekirdağ", "Deniz", "Tesis olanaklarıyla sahil kampı isteyenler için."),
        Campsite("Adoyacı Camping", "Tekirdağ", "Elmalı köyündeki doğal yaşam çiftliği kamp seçeneği.", "Olanakları ve rezervasyonu işletmeden öğrenebilirsin.", TEKIRDAG, "Adoyacı Camping Elmalı Tekirdağ", "Doğa", "Kırsal ortamda bir kamp kaçamağı için seçkimizde."),
        Campsite("Borçka Karagöl", "Artvin", "Artvin'in kamp ve karavan turizmi listesinde yer alan göl çevresi.", "Güncel kamp bölgesini ve izin koşullarını yerel yönetimden doğrula.", ARTVIN, "Borçka Karagöl Artvin", "Göl · Orman", "Göl manzaralı bir doğa rotası arayanlar için."),
        Campsite("Şavşat Karagöl", "Artvin", "Artvin'in resmî kamp ve karavan rotaları arasında yer alıyor.", "Güncel kamp alanı ve koşullarını gitmeden önce doğrula.", ARTVIN, "Şavşat Karagöl Artvin", "Göl · Orman", "Göl ve orman odaklı bir gezi planlayanlar için."),
        Campsite("Bueno Kamping", "İzmir", "İsmetpaşa Mahallesi Mersinaki Caddesi'nde listelenen çadırlı kamp yeri.", "Olanaklar ve rezervasyon için işletmeyle iletişime geç.", IZMIR, "Bueno Camping Foça İzmir", "Tesis", "İzmir gezisinde işletmeli kamp alanı arayanlar için."),
        Campsite("Deniz Kamping", "İzmir", "Bademli Mahallesi'nde resmî listede yer alan kamp yeri.", "Güncel tesis olanaklarını işletmeden öğren.", IZMIR, "Deniz Camping Bademli Dikili İzmir", "Tesis", "Dikili çevresini keşfederken kamp konaklaması için."),
        Campsite("İkizler Kamping", "İzmir", "Bademli Mahallesi'nde listelenen bir kamp tesisi.", "İşletmeden güncel çalışma ve rezervasyon bilgisini al.", IZMIR, "İkizler Camping Bademli Dikili İzmir", "Tesis", "Bademli çevresindeki kamp seçeneklerini karşılaştırmak için."),
        Campsite("Torasan Kamping", "İzmir", "Urla Özbek Mahallesi'nde listelenen kamp tesisi.", "Özbek Mahallesi, 6111 Sokak, No:20; güncel bilgiyi tesisten doğrula.", IZMIR, "Torasan Camping Özbek Urla İzmir", "Tesis", "Urla rotasına kamp konaklaması eklemek isteyenler için."),
        Campsite("Maki Boyadağ", "İzmir", "Kösedere çevresinde listelenen kafe ve kamp alanı.", "Yukarı Boyabağ Küme Evleri; olanakları işletmeden öğren.", IZMIR, "Maki Boyadağ Kösedere İzmir", "Tesis", "Karaburun çevresindeki kamp seçeneklerini keşfetmek için.")
    )
}

fun money(kurus: Long): String = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.forLanguageTag("tr-TR")).format(java.math.BigDecimal.valueOf(kurus).movePointLeft(2))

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
    return Product(id, name, category, price, stock.toInt(), description, fields["symbol"] as? String ?: "⛺", onSale, (fields["imageUrls"] as? List<*>)?.mapNotNull { (it as? String)?.let(::photoUrl) }.orEmpty())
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

/** Accept only a direct HTTPS URL, without credentials or a fragment. */
fun photoUrl(value: String): String? = runCatching {
    val text = value.trim()
    val uri = java.net.URI(text)
    text.takeIf { it.length in 1..2048 && uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() && uri.rawUserInfo == null && uri.rawFragment == null }
}.getOrNull()
