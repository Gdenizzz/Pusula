# Pusula

Kamp malzemeleri alışverişi ve kamp alanı keşfi için Kotlin/Jetpack Compose ile geliştirilmiş Android ders projesi. Staj projesinden bağımsızdır. Yalnızca **Admin** ve **User** rolleri vardır.

## Dosyaları anlamak için başlangıç

1. [Dosya yapısı rehberi](docs/dosya-yapisi.md): Hangi klasör ne işe yarıyor?
2. `app/src/main/java/com/pusula/app/MainActivity.kt`: Uygulama nereden açılıyor ve hangi ekrana gidiliyor?
3. `ui/store/StoreContent.kt`: Mağaza ekranı nasıl oluşturuluyor?
4. `presentation/CustomerViewModel.kt`: Sepet, favoriler ve tema nasıl yönetiliyor?
5. `data/Orders.kt`: Sipariş ve stok işlemleri nasıl yapılıyor?
6. [Sunum rehberi](docs/sunum-rehberi.md): Hocaya anlatılacak akışlar ve kod soruları.

## Ana klasörler

| Klasör | İçerik |
| --- | --- |
| app | Telefonda çalışan Android uygulaması |
| server | Render’da çalışan Node.js servisi |
| firebase | Veritabanı güvenlik kuralları ve anonim yedek |
| docs | Rapor, mimari açıklaması, sunum ve teslim belgeleri |
| tools | İmzalı sürüm hazırlama ve bakım komutları |
| gradle | Projeyi aynı Gradle sürümüyle derleyen wrapper dosyaları |
| secrets | Yerel imzalama ve özel ayarlar; paylaşım dışı |

## Android Studio’da açma

Bu README’nin bulunduğu Pusula kök klasörünü aç. `app/build` altını proje olarak açma. Bu ortamda Gradle JDK `C:/Program Files/Java/jdk-23` olarak ayarlanmıştır; başka bilgisayarda `gradle.properties` içindeki JDK yolu güncellenir. Minimum Android API 26, compile/target API 36’dır. Firebase Android istemci dosyası `app/google-services.json` konumundadır.

```powershell
./gradlew.bat assembleDebug testDebugUnitTest
```

Ekran önizlemeleri `PusulaPreviews.kt` dosyasındadır. Bunlar uygulama ekranlarının örnek verilerle çizilmiş tasarım görünümleridir. Çalışan uygulama Run ile emülatörde veya telefonda açılır.

## Nasıl çalışıyor?

- Giriş için Firebase Authentication; ürün, sipariş ve roller için Cloud Firestore kullanılır.
- Render servisi yönetici hesap işlemleri, kamp kaynağı ve APK güncelleme bilgisini sunar.
- Kamp kayıtları tek OpenStreetMap/Overpass kaynağından; hava tahmini Open-Meteo’dan gelir.
- Kullanıcı sipariş oluşturur. Stok, yönetici onayında atomik işlemle düşer.
- Ürün ve kamp favorileri, sepet ve tema cihazda saklanır; hesap kayıtları UID ile ayrılır.
- Sipariş PDF’si bir sipariş belgesidir; resmî fatura veya ödeme belgesi değildir.

Ayrıntılar: [Mimari](docs/mimari.md), [Veri modeli](docs/veri-modeli.md), [Sunucu kurulumu](server/README.md), [Yedek geri yükleme](firebase/export/README.md).

## Güncel teslim

Kaynak sürüm 1.0.8, sürüm kodu 10. İmzalı direct APK telefona kurulum/güncelleme içindir; release AAB Google Play hazırlığı içindir. [Güncelleme hazırlama](docs/guncellemeler.md) ve [teslim kontrol listesi](docs/teslim-kontrol-listesi.md) güncel adımları açıklar.

Proje tek bir `Pusula` kökünden açılır. Rapor `docs/rapor`, anonim veritabanı yedeği `firebase/export` içindedir. Fiziksel telefon sonuçları ve herkese açık paylaşım bağlantısı beklenmektedir.
