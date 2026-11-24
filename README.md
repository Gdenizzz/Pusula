# Pusula

Kamp malzemeleri alışverişi, kamp alanı keşfi ve kamp konumuna göre hava tahmini sunan **Android** ders projesi. Kotlin ve Jetpack Compose ile geliştirilmiştir. iOS sürümü içermez. Staj projesinden bağımsız bir depodur.

## Mimari

Compose arayüzü, ViewModel durum yönetimi ve repository/veri erişimi ayrılmıştır. Sepet/favoriler için `CustomerViewModel`, oturum abonelikleri için `SessionViewModel` kullanılır. Mevcut controller sınıflarının bir kısmı korunmuştur. Katmanlar, sorumluluklar ve sınırlar: [Mimari açıklaması](docs/mimari.md).

## Google Play hazırlığı

İmzalı paket, mağaza metni, 512×512 simge, 1024×500 tanıtım grafiği, ayrı test emülatörü görselleri, Veri Güvenliği ve uygulama içeriği hazırlıkları [docs/play-store](docs/play-store/README.md) altındadır. Gizlilik ve hesap silme sayfaları mevcut hesap servisindedir. Uygulama içinde kalıcı silme, pasifleştirmeden ayrı bir işlem olarak sunulur. Google Play’e gönderim/yayın yapılmamıştır.

## APK güncellemeleri

Play Store dışında kurulan `direct` sürüm, açılışta ve profilden güncellemeyi kontrol eder; yeni sürüm indirmesini tarayıcıda açar. Android son kurulum onayını kullanıcıdan alır. Mağazaya yönelik `release` APK/AAB içinde dış güncelleyici bulunmaz. İlk 1.0.3 direct APK bir kez kurulur. [Akış ve yeni sürüm hazırlama](docs/guncellemeler.md).

## Özellikler

- Firebase Authentication ile kayıt, giriş, e-posta doğrulama, ayrı şifre sıfırlama, ad/e-posta güncelleme ve hesap pasifleştirme.
- Standart kullanıcı ve yönetici için ayrı çalışma alanları; yetkiler Firestore kuralları ve sunucu tarafından da doğrulanır.
- Ürün listesi, arama / kategori filtresi, iki sütunlu kartlar, ürün görseli ve detayı.
- Kullanıcıya göre yerel sepet / favoriler; sipariş oluşturma ve takip.
- Yönetici ürün / kullanıcı / sipariş yönetimi. Onay sırasında fiyat ve stok kontrolü ile atomik stok düşürme; reddetmede stok değişmez.
- Uygulama içi yönetici sipariş bildirimleri; bildirime dokununca ilgili sipariş detayı.
- Keşfet ve haritada OpenStreetMap / Overpass tek kamp kaynağı; mevcut Pusula servisi üzerinden ortak önbellek.
- Kamp detayında **Open-Meteo** ikinci API'si: seçilen alanın koordinatlarına göre güncel ve üç günlük hava tahmini.
- Sipariş belgesini PDF kaydetme; bu belge ödeme veya resmî fatura değildir.
- Ortak açık/koyu tema, özgün Pusula simgesi ve Android Studio'da 22 tasarım örneğinin açık/koyu çiftleri.

## Android Studio'da açma

Bu README'nin bulunduğu kök `Pusula` klasörünü açın. `app/build` altındaki derlenmiş dosyaları proje olarak açmayın.

- JDK: Gradle 8.11.1 ile uyumlu JDK; bu ortamda `C:\Program Files\Java\jdk-23` kullanıldı. `gradle.properties` içindeki `org.gradle.java.home` yolunu kendi bilgisayarınızdaki JDK konumuna göre düzenleyin.
- Gradle 8.11.1, Android Gradle Plugin 8.9.2, Kotlin 2.1.20.
- Android minimum API 26; compile / target API 36.
- Firebase Android istemci dosyasını `app/google-services.json` konumuna koyun. Bu dosya Git'te tutulmaz. Hizmet hesabı özel anahtarıyla karıştırmayın.
- `PUSULA_ACCOUNT_API_URL`, `gradle.properties` içinde mevcut HTTPS servisini belirtir.

```powershell
./gradlew.bat assembleDebug testDebugUnitTest lintDebug --console=plain
```

Önizlemeler: `app/src/main/java/com/pusula/app/PusulaPreviews.kt` → Split / Design → Build & Refresh. Kamp ekranları `04 · Kamp alanları` grubundadır. Örnekler Firebase'e veya canlı API'lere bağlanmaz. Harita, tasarım önizlemesinde sabit çizim; uygulamada canlı WebView'dur.

## İmzalı Android sürümü

```powershell
./tools/Setup-ReleaseSigning.ps1
./gradlew.bat assembleRelease bundleRelease --console=plain
```

Kaynak sürüm **1.0.7**, `versionCode=9`. Telefon için imzalı paket `server/releases/pusula.apk` konumundadır. Mağaza paketi ayrıca derlenir; Play Store için APK `app/build/outputs/apk/release/app-release.apk`, AAB `app/build/outputs/bundle/release/app-release.aab` altında oluşur. Anahtar ve şifre ayarları yalnızca Git dışında `secrets/` klasöründedir. Bu dosyaları birlikte özel olarak yedekleyin; paylaşım paketine koymayın. İlk anahtar var ise kurulum betiği onu değiştirmez.

Telefon için güncelleme özellikli imzalı APK, `tools/Prepare-DirectUpdate.ps1` ile `direct` derlemesinden hazırlanır. [İndir](https://pusula-hesap-servisi.onrender.com/download). Mağaza AAB dosyasında dış güncelleme kodu bulunmaz.

Release ile debug sertifikaları farklıdır; birbirlerinin üzerine doğrudan güncelleme olarak kurulmazlar. Mevcut kullanıcı verilerini silmek yerine ayrı test cihazı / emülatörü kullanın. Teslim hazırlığında kullanılan emülatör ayrı bir geçici kullanıcı veri dosyasıyla başlatılmıştır.

## Sunucu ve veritabanı

Mevcut tek Node.js / Render servisi hesap yönetimi ve kamp verisi içindir. Yeni bir sunucu kurulmaz. Normal uygulama kullanıcı arayüzü Android'dedir. Sunucu kurulumu ve kurallar için [server/README.md](server/README.md) ve [firebase/README.md](firebase/README.md) dosyalarına bakın.

[firebase/export](firebase/export) gerçek veriden üretilmiş anonimleştirilmiş, tür bilgili JSON dışa aktarımını içerir. Format ve geri yükleme adımları [yedek açıklamasında](firebase/export/README.md) bulunur. Tam özel kopya `server/.local/backups/` altındadır ve Git / teslim ZIP'ine dahil edilmez. Kopyalar hizmet hesabı anahtarı, kullanıcı parolası, parola özeti veya oturum belirteci içermez.

## Kontroller — 23 Kasım 2026

Kalıcı hesap silme için ayrıca Firestore toplu temizlik ve gerçek Auth emülatörü → HTTP akışını kapsayan iki entegrasyon testi geçti. Mağaza görselleri için ayrı dışa aktarım testi de başarılıdır.

- 64 Android birim testi.
- 47 Node.js sunucu / yedek / web silme / APK dağıtım testi.
- 10 Firestore güvenlik kuralı testi ve 1 gerçek JSON geri yükleme testi; yalnızca yerel `demo-*` emülatör projelerinde, 18 Kasım doğrulaması. Bu güncellemede Firestore kuralları değişmedi.
- 22 Android cihaz testi; kamp, hava durumu ve sürüm kontrolü canlı API istekleri dahil. Ayrıca 1.0.2 → 1.0.3 imzalı kurulum yükseltmesinde sepet, favoriler ve tema korundu.
- İmzalı APK kurulumu / açılışı, APK ve AAB imzaları, Android lint ve 64-bit yerel kütüphanelerin 16 KB hizalaması kontrol edildi.

```powershell
cd server
npm ci
npm test
npm run test:rules
```

Gerçek telefonda son hesap / sipariş kullanıcı akışları, fiziksel cihaz bağlı olmadığı için tamamlandı olarak işaretlenmemiştir. Otomatik testler bunların birebir yerine geçtiği iddiası değildir.

## Teslim ve sunum

- [Teslim kontrol listesi](docs/teslim-kontrol-listesi.md)
- [Sunum ve kod açıklama rehberi](docs/sunum-rehberi.md)
- [Veri modeli](docs/veri-modeli.md)
- [Hava durumu](docs/hava-durumu.md)
- [Tasarım önizlemeleri](docs/tasarim-onizlemeleri.md)
- Güncel rapor `docs/rapor/231307024.pdf` dosyasındadır.

Sipariş e-postası / SMS, uygulama kapalıyken telefon bildirimi, galeriden görsel yükleme ve GPS ile yakın alan arama bu sürümün kapsamında değildir. Kayıt doğrulama ve parola sıfırlama e-postaları ile uygulama içi bildirimler çalışır.

## Hazırlanan 1.0.4 — Bulunduğum yerde hava durumu

Mağaza ana ekranında isteğe bağlı yaklaşık konum hava kartı vardır; kamp alanının üç günlük tahmini kendi detayındadır. Yalnızca ACCESS_COARSE_LOCATION kullanılır; arka plan konumu alınmaz. Yerel konum hesabın adresine veya veritabanına yazılmaz, kamp önbelleğine eklenmez. Açık/koyu ve izin durumu tasarım önizlemeleri eklendi. 24 Kasım: 68 birim ve konum/kamp hava durumu için 12 hedefli cihaz testi başarılı. Konum kartı 1.0.4 ile eklendi. 1.0.5 sürümünde kart, sistem çubuğu kontrastı ve klavye yerleşimi iyileştirildi. Önceki rapor ve teslim ZIP’i ayrıca güncellenmelidir. Ayrıntılar docs/hava-durumu.md içindedir.

## 1.0.5 arayüz düzeltmeleri

Ana ekrandaki hava kartı daha kısa, açık/koyu tema ile uyumlu mavi yüzey ve simgeli hava koşuluyla gösterilir. Yenileme 48 dp erişilebilir simge düğmesidir; rüzgâr/yağış değerleri Türkçe sayı biçimindedir. Kampın üç günlük tahmini detay sayfasında kalır. Sistem saati ve bildirim simgelerinin açık/koyu rengi uygulama temasını izler. Scaffold boşluğu tüketilerek klavye yüksekliği bir kez uygulanır; kullanıcı ve yönetici alt menüleri klavye açıkken gizlenir. İki normal kullanıcı test hesabı için erişim bilgileri yalnızca Git dışında secrets/manual-test-access.json dosyasındadır.

## 1.0.6 — Ürün/kamp favorileri ve üst hava göstergesi

Ürün kartı ve detayındaki kalp, ürünü o hesabın ürün favorilerine ekler/çıkarır. Favorilerim altında Ürünler ve Kamp alanları ayrı seçimlerdir. Eski kamp kayıtları korunur; iki tür farklı yerel anahtarlarda kullanıcı UID’sine göre saklanır ve hesap silmede temizlenir. Satıştan kaldırılan ürünün favori kimliği veri yüklenemedi diye silinmez. Büyük hava kartı kaldırılmıştır; sıcaklık ve kısa koşul simgesi üst panelin sağındadır. İzin/yenileme/hata seçenekleri göstergeye dokununca açılır; kampın üç günlük tahmini kendi detayında kalır.

Değişen UI bileşenleri ui/favorites, ui/store ve ui/weather paketlerindedir; hesap durumu CustomerViewModel, kalıcılık UserPreferencesRepository üzerinden yönetilir. Firebase varsayılan e-posta gönderimi Türkçe/Pusula gönderen adıyla ayarlandı; özel logolu HTML gövde Firebase tarafından etkinleştirilmedi. Hazır şablonlar ve doğrulama aracı server/mail ve server/scripts/configure-auth-emails.js içindedir; ücretli SMTP veya yeni sunucu eklenmedi.

## 1.0.7 — Harita odaklı Keşfet ve görsel düzen

Keşfet doğrudan etkileşimli harita ile açılır. Uzun kaynak, tarih ve seçim açıklamaları Harita bilgileri düğmesindedir; gerekli küçük harita atfı korunur. Arama ve tür filtreleri haritanın altındadır. Harita araçları simge düğmeleridir; tam ekran görünümü ve Türkiye sınırlarına dönme korunur. Açık/koyu yüzeyler, kartlar ve alt menü ortak orman yeşili palete uyar. Favorilenmiş ürün ve kamp kalpleri kırmızı dolgulu, kısa renk/ölçek geçişlidir. Yeni bileşenler ui/camps ve ui/components altındadır. Yeni hizmet, izin veya veri kaynağı eklenmedi.
