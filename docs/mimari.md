# Pusula mimarisi

Mobil uygulamalarda da katmanlı mimari kullanılır. Bu projede Compose arayüzü, ViewModel durum yönetimi ve veri erişimi ayrılmıştır. Ayrı Gradle modülleri yerine aynı Android modülü içinde paketler kullanılır. Bu ölçek için her işlem başına use-case sınıfı veya ayrı bir domain modülü eklenmemiştir.

## Akış ve sorumluluklar

`Compose ekranı → CustomerViewModel → UserPreferencesRepository → LocalPreferences`

- `ui/store/StoreContent.kt`: mağaza ve ürün detayı çizimi; veri kaydetmez. Arama/filtre ve seçili ekran gibi geçici arayüz durumu Compose tarafındadır.
- `presentation/CustomerViewModel.kt`: salt okunur `StateFlow<CustomerUiState>` sunar; sepet miktarı, stok sınırı, favoriler, tema ve hesap değişimi işlemlerini yönetir. Android Context, SharedPreferences veya Firebase kullanmaz.
- `data/UserPreferencesRepository.kt`: kalıcılık sözleşmesi ve yerel uygulaması. Uygulama Context'i sadece yerel adaptörde kullanılır. Aynı sözleşmenin bellek uygulamasıyla birim testi yapılır.
- `data/LocalPreferences.kt`: UID bazlı sepet, favori ve okunmuş bildirim anahtarları; ortak cihaz teması.
- `presentation/SessionViewModel.kt`: mevcut AuthController, ProductCatalog ve Orders nesnelerini sahiplenir. Doğrulanmış hesap ve sunucudan doğrulanmış role göre veri aboneliklerini açar. Activity yeniden yaratılınca aynı ViewModelStore üzerinden korunur; `onCleared` sırasında abonelikler ve auth işleri kapanır. Hesap/rol değişiminde eski sipariş aboneliği durdurulur.
- `data/`: Firestore ürün/sipariş erişimi, HTTP API'leri, hava ve kamp önbellekleri, veri modelleri ve saf hesaplama işlevleri.
- `auth/`, `admin/`: hesap ve yönetici özellikleri; admin ekranı istemcide ayrıdır, asıl yetki kontrolleri Firestore kuralları ve sunucuda da uygulanır.

## Önemli sınırlar

Bu bir **kademeli MVVM düzenlemesidir**. Mevcut `AuthController`, `ProductCatalog`, `Orders` ve bazı admin durum sahipleri Compose gözlemlenebilir durumlarını sunar; bunların tamamı saf repository + StateFlow biçimine dönüştürülmüş değildir. Kamp/hava kartlarının kendilerine özgü durum sahipleri de vardır. Bu nedenle uygulama bütünü için eksiksiz Clean Architecture veya her ekranı kapsayan MVVM iddiasında bulunulmaz.

Sepete ekleme gerçek stoğu azaltmaz. Siparişin admin tarafından onayında stok ve fiyat Firestore transaction içinde yeniden kontrol edilir ve atomik güncellenir. ViewModel'deki miktar sınırı kullanıcı deneyimini destekler; sunucu kuralının yerine geçmez.

Hesap değiştiğinde önceki kullanıcının yerel verileri yeni ekranda gösterilmez. Çıkışta görünür sepet/favoriler temizlenir, hesaba ait yerel kayıtlar korunur. Geciken sipariş başarı yanıtı yalnızca siparişi oluşturan UID'nin sepetini temizler. Bağlantı hatası veya henüz doğrulanmamış boş ürün listesi kayıtlı sepeti silmez.

## Backend

`server/src/http.js` HTTP katmanı, `service.js` iş/yetki kuralları, `firebase.js` Firebase adaptörü; `camps.js` kamp kaynağı ve önbellek işlemleridir. Android'deki ViewModel bir backend katmanı değildir; ekranın durumunu ve eylemlerini yönetir. Yeni sunucu veya ücretli servis eklenmemiştir.

## Doğrulama

CustomerViewModel testleri hesap ayrımı, çıkış, misafir erişimi, stok sınırı, doğrulanmamış katalog, geciken sipariş yanıtı, eski favori anahtarları ve tema kalıcılığını kapsar. Android yaşam döngüsü testi Activity yeniden yaratıldığında ViewModel kimliğinin ve temasının korunduğunu kontrol eder.

Kaynak: [Android mimari önerileri](https://developer.android.com/topic/architecture/recommendations).

## Kalıcı hesap silme

Arayüzdeki açık onay/yeniden şifre doğrulaması `AuthController.deleteAccount` üzerinden `POST /v1/me/delete` çağırır. Sunucuda `service.js` kimlik, güncel giriş ve sahiplik kontrollerini; `account-data.js` yalnızca bu UID ile ilişkili Firestore kayıtlarını temizlemeyi yürütür. Kısmi hatada silme isteği `deleting` durumuyla kalıcıdır ve eski veri erişimi kapanır. Mevcut sunucu bakım görevi işlemi yeniden dener. `public-pages.js` HTTP sunum katmanıdır; gizlilik ve uygulama dışı silme akışı için yeni bir sunucu kurulmamıştır. Web şifresi doğrudan Firebase'e gönderilir; Pusula sunucusu yalnızca kısa ömürlü belirteci alır.

## Dağıtım kanalı ve güncelleme

`app/src/debug/java/com/pusula/app/updates` yalnızca direct/debug derlemelerindedir; repository ve ViewModel ile sürüm kontrolü yapar. `src/release` mağaza sürümü için aynı arayüz bağlantı noktasının ağ/indirme içermeyen uygulamasını sağlar. Bu ayrım çalışma zamanı bayrağı yerine derleme kaynaklarıyla yapılır. HTTP dağıtımı `server/src/updates.js` içindedir; APK dosyası hash/boyut doğrulamasından sonra sunulur. Ayrıntılar `docs/guncellemeler.md` içindedir.

## Ürün favorileri ve kısa hava göstergesi — 1.0.6

CustomerViewModel ürün favorilerini productFavorites durumunda tutar; UserPreferencesRepository üzerinden ayrı favorite_products_UID anahtarına yazar. Kamp kayıtlarının eski favorite_camps_UID anahtarı korunur. Hesap değişiminde iki küme birlikte değiştirilir; misafir işlem yapamaz; kalıcı hesap silmede iki kayıt türü de temizlenir. Satıştan kaldırılma veya ağ hatası tek başına ürün favorisini silmez.

ui/favorites altında ortak ürün kalbi, kategori seçimleri ve ürün/kamp favori içeriği bulunur. ui/store/ProductCards aynı ürün kartını mağazada ve favorilerde kullanır. MainActivity yalnızca durum bağlama ve gezinmeyi yapar. ui/weather üst panelin kısa göstergesini ve izin/yenileme penceresini içerir; LocationRepository ve LocalWeatherViewModel veri/durum sorumluluğunu korur. SMTP/e-posta ayarı Android ekranlarına taşınmaz; server/mail tasarımları ve yerel yapılandırma aracı ayrıdır.

## Ortak görsel bileşenler — 1.0.7

ui/components/FavoriteToggleButton ürün ve kamp için ortak, durum taşımayan kırmızı kalp düğmesidir. Kalıcılık ve UID ayrımı CustomerViewModel/UserPreferencesRepository içinde kalır. ui/camps/CampListCard keşif ve favori kamp listesince paylaşılır; CampMapToolbar ve CampMapInfo harita araçları ile açıklamaları ayırır. TurkeyCampMap WebView yaşam döngüsünü ve güvenli köprüyü yönetir. Tema ve renk geçişleri veri katmanına bağımlı değildir.
