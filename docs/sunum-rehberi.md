# Pusula canlı sunum ve kod rehberi

## 7–10 dakikalık gösterim

1. **Amaç ve araçlar:** Kamp alışverişi, alan keşfi ve konuma göre hava tahmini. Kotlin dil, Jetpack Compose arayüz aracıdır. Firebase hesap / iş verilerini, Node.js servisi ayrıcalıklı hesap işlemlerini yönetir.
2. **Kullanıcı hesabı:** Önceden doğrulanmış test hesabıyla giriş yapın. Profilde ad güncelleme, e-posta değiştirme, şifre sıfırlama ve hesap pasifleştirme seçeneklerini gösterin. Sunum hesabını yanlışlıkla pasifleştirmeyin; onay penceresinden vazgeçilebilir.
3. **Mağaza ve sepet:** Kategori / arama, ürün detayı, adet değiştirme, toplam. Sepete eklemenin stok azaltmadığını açıklayın. Küçük ve kontrollü bir test siparişi oluşturun.
4. **Yönetici:** Ayrı yönetici hesabıyla giriş yapın. Zil → ilgili sipariş → onay. Ürün stok değişimini gösterin. Aynı siparişin yeniden onaylanamayacağını açıklayın.
5. **İki API / iki ekran:** Keşfet'te kamp haritası / liste; seçilen kampın detayında Open-Meteo hava tahmini. İlk işaret dokunuşu bilgi kutusu, ikinci dokunuş veya detay seçimi alan detayına gider. Hava verisi telefonun konumundan değil kamp koordinatlarından alınır.
6. **Veri ve test:** ERD, sipariş onay pseudocode'u, güvenlik kuralları ve test tablosu. JSON yedek / geri yükleme açıklaması. Geri yüklemeyi gerçek veritabanında çalıştırmayın; izole emülatör testi vardır.
7. **Teslim:** 5 sayfalık rapor, kaynak kodu, anonimleştirilmiş yedek ve imzalı 1.0.0 APK/AAB. Fiziksel telefon kontrollerinin durumunu doğru belirtin.

## Sık sorulabilecek sorular

**Java mı Kotlin mi?** Kotlin. `data class`, `val/var`, fonksiyon, koşul, null güvenliği ve koleksiyon işlemleri Kotlin'dir. `@Composable`, `Column`, `Row`, `Text` ise Kotlin ile kullanılan Compose arayüz bileşenleridir.

**iOS'ta çalışır mı?** Bu proje Android hedeflidir. Kotlin dili kullanılması otomatik iOS desteği sağlamaz. Projede `commonMain/iosMain` kaynak setleri bulunan bir Kotlin Multiplatform yapısı yoktur. İsterlerde iOS talep edilmemiştir.

**Parolalar hangi koleksiyonda?** Firestore'da veya yerel tercihlerde saklanmaz; Firebase Authentication yönetir. Yönetici diğer kullanıcıların parolalarını göremez.

**Admin yetkisi sadece bir düğme mi?** Hayır. Uygulamada ayrı menü, Firestore'da `admins/{uid}.enabled`, sunucuda kimlik ve rol kontrolü bulunur. İstemci kendine admin rolü veremez.

**Neden admin uygulaması aynı APK'da?** Giriş yapan kişinin rolü farklı çalışma alanını açar. User ve Admin yetkileri hem arayüzde hem veri erişiminde ayrılır. Admin müşteri gibi sipariş veremez.

**Stok ne zaman düşer?** Sipariş oluşturulunca `pending` olur, stok rezervasyonu yapılmaz. Admin onayında sipariş ve ürünler transaction içinde yeniden okunur; fiyat / stok / durum geçerliyse stoklar ve sipariş durumu birlikte yazılır.

**İki kişi son ürünü alırsa?** Onay transaction'ı güncel stoğu kontrol eder. Yetersiz kalan onay başarısız olur; stok kısmen düşürülmez.

**Neden iki API?** Keşfet'teki kamp verisi Overpass / OpenStreetMap'ten gelir. Kamp detayındaki hava verisi Open-Meteo'dan gelir. Google Haritalar yol tarifi bağlantısını ikinci API gibi saymıyoruz.

**Haritada her kamp alanı var mı?** Hayır. Kaynakta adı / geçerli koordinatı bulunan kayıtlardan, il başına bilgisi en dolu en fazla beş alan seçilir. Bu ziyaretçi puanı sıralaması veya kamp izni garantisi değildir.

**İnternet kesilirse?** Kamp kayıtlarında son alınan veri / tarih korunur. Hava kartında aynı konuma ait bellek önbelleği varsa eski veri uyarıyla gösterilir; yoksa hata / yeniden deneme çıkar. Başka şehrin veya sahte hava verisinin kullanılması söz konusu değildir.

**Önizlemeler neden farklı?** Studio örnek verileriyle tasarımı gösterir. `LocalInspectionMode` harita WebView'sini ve canlı hava isteğini önizlemede çalıştırmaz. Gerçek uygulama canlı servisleri kullanır.

**Favoriler bulutta mı?** Cihazda ve kullanıcı UID'sine göre ayrı tutulur. Aynı cihazda hesaplar karışmaz; farklı telefonlar arasında otomatik eşitlenmez.

**Bildirim türü nedir?** Uygulama içi yönetici sipariş bildirimi. Zil okunmamış sayısını gösterir; seçilen siparişin güncel detayına gider. SMS veya uygulama kapalıyken push bildirimi değildir.

**PDF fatura mı?** Hayır. Sipariş kalemlerini ve toplamı gösteren belgedir; ödeme veya resmî fatura olarak sunulmaz.

**Yedek neden JSON?** Firestore NoSQL verileri SQL olarak dışa aktarılmaz. Bu projede tür bilgili JSON ve geri yükleme betiği vardır. Timestamp nanosaniyesi, belge referansı ve diğer alan türleri korunur. Paylaşım kopyasındaki kişisel alanlar anonimleştirilir.

**İmzalı sürüm neden ayrı?** Release APK/AAB proje sahibinin özel anahtarıyla imzalanır. Debug anahtarı farklıdır. Yeni sürümler için release anahtarı korunur ve Git'e yüklenmez.

## Kodda bakılacak yerler

| Konu | Dosya / işlev |
| --- | --- |
| Ana gezinme, kullanıcı / admin ayrımı | `MainActivity.kt`, `admin/AdminWorkspace.kt` |
| Kotlin veri sınıfları ve sepet | `data/Catalog.kt`, `CustomerScreenItems.kt` |
| Auth işlemleri | `auth/AuthController.kt`, `auth/AuthPanel.kt`, `auth/AccountSettings.kt` |
| Rol / kayıt erişimi | `firebase/firestore.rules`, `server/src/service.js` |
| Sipariş onayı | `data/Orders.kt` → `approvedStocks`, `Orders.decide` |
| Kamp seçimi / cache | `data/CampSelection.kt`, `data/MapCamps.kt`, `server/src/camps.js` |
| Harita etkileşimi | `TurkeyCampMap.kt`, kamp haritasının yerel HTML dosyaları |
| Hava durumu | `data/CampWeatherRepository.kt`, `CampWeatherCard.kt` |
| Kullanıcıya göre tercihler | `data/LocalPreferences.kt` |
| Sipariş PDF'si | `OrderDocument.kt`, `OrderPanel.kt` |
| JSON yedek | `server/scripts/export-data.js`, `backup-codec.js`, `restore-data.js` |

Ezberlemek yerine her işlemin girdisini, kontrolünü, kaydedildiği yeri ve hata halinde ne yaptığını açıklayın.

## Mobil mimari

Mobil tarafta arayüz, ViewModel ve repository/veri erişimi ayrımı vardır. `CustomerViewModel` kullanıcı durumunu yönetir; `SessionViewModel` veri aboneliklerini Activity yaşam döngüsünden bağımsız sahiplenir. Arayüz eylemi ViewModel’e iletir, güncel durumdan çizilir. Mevcut AuthController ve bazı veri durum sahipleri korunmuştur; tüm projeyi eksiksiz Clean Architecture olarak adlandırmayın. Ayrıntılar `docs/mimari.md` içindedir.
