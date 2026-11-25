# Pusula dosya yapısı

Asıl proje `C:/Users/agize/source/repos/Pusula` klasörüdür. OneDrive çalışma alanındaki `output/teslim` ise paylaşılacak dosyaları tutar; ikinci bir uygulama projesi değildir.

## Önce şu üç bölümü ayır

- **app:** Telefona kurulan uygulama.
- **server:** Render sunucusunda çalışan servis.
- **firebase:** Veritabanı güvenlik kuralları ve dışa aktarılmış yedek.

```text
Pusula/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/pusula/app/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── ui/             Ekran parçaları
│   │   │   │   ├── presentation/   Ekran durumunu yöneten ViewModel’ler
│   │   │   │   ├── data/           Veri modelleri, kayıt ve API işlemleri
│   │   │   │   ├── auth/           Giriş, kayıt ve hesap işlemleri
│   │   │   │   └── admin/          Yönetici ekranları
│   │   │   ├── res/               Yazılar, simgeler, görseller ve Android ayarları
│   │   │   ├── assets/            Harita dosyaları ve il sınırları
│   │   │   └── AndroidManifest.xml İzinler ve uygulama başlangıcı
│   │   ├── debug/                Debug/direct APK güncelleme kodu
│   │   ├── release/              Mağaza sürümüne özel bağlantı kodu
│   │   ├── test/                 Bilgisayarda çalışan birim testleri
│   │   ├── testDebug/            Güncelleme birim testleri
│   │   ├── androidTest/          Android cihaz/emülatör testleri
│   │   └── androidTestDebug/     Debug/direct güncelleme ekranı testleri
│   └── build.gradle.kts          Android bağımlılıkları ve sürüm bilgisi
├── server/
│   ├── src/                      Sunucunun çalışan kodu
│   ├── public/                   Gizlilik, hesap silme ve indirme sayfaları
│   ├── data/                     Aynı kamp kaynağının başlangıç önbelleği
│   ├── releases/                 Sunucunun sunduğu güncel APK ve sürüm kaydı
│   ├── scripts/                  Yedekleme ve yönetim araçları
│   └── test/                     Sunucu ve güvenlik testleri
├── firebase/
│   ├── firestore.rules           Kim hangi veriyi okuyabilir/değiştirebilir?
│   └── export/                   Paylaşılabilir anonim yedek
├── docs/                         Rapor ve açıklamalar
├── tools/                        Derleme/dağıtım araçları
├── gradle/                       Gradle wrapper
└── secrets/                      Özel yerel dosyalar; paylaşılmaz
```

`java` klasörünün içinde `.kt` dosyaları olması normaldir. Klasör adı java olsa da kodumuz Kotlin’dir.

## En önemli dosyalar

| Dosya | Sorusu |
| --- | --- |
| MainActivity.kt | Uygulama açılınca hangi ekran gösteriliyor? |
| PusulaPreviews.kt | Android Studio’da tasarımları nasıl görebiliyorum? |
| PusulaTheme.kt | Açık/koyu renkler ve yazı stilleri nerede? |
| ui/store/StoreContent.kt | Mağaza ve ürün detayı nasıl çiziliyor? |
| ui/store/ProductCards.kt | Ürün kartı ve favori kalbi nerede? |
| presentation/CustomerViewModel.kt | Kullanıcının sepet/favori/tema durumu nasıl yönetiliyor? |
| data/LocalPreferences.kt | Cihazdaki kullanıcı kayıtları nerede tutuluyor? |
| data/Orders.kt | Sipariş ve stok işlemleri nerede? |
| data/MapCamps.kt | Kamp verisi nasıl alınıp önbelleğe kaydediliyor? |
| data/CampWeatherRepository.kt | Hava tahmini nasıl getiriliyor? |
| server/src/index.js | Sunucu nereden başlıyor? |
| server/src/http.js | Gelen isteğin hangi işleme gideceği nasıl belirleniyor? |
| server/src/service.js | Yönetici hesap işlemlerinin kuralları nerede? |
| server/src/firebase.js | Sunucu Firebase’e nasıl bağlanıyor? |

## Mantığı nasıl okuyacaksın?

Bir işlem seçip sırayla izle: **ekran → ViewModel/veri sınıfı → kayıt veya API işlemi**. Örneğin favori kalbi `ui` içinde çizilir, kullanıcı durumu `CustomerViewModel` ile değişir, kalıcı kayıt `LocalPreferences` ile yapılır. Ekran dosyasının tek başına bütün veritabanını yönetmesini bekleme.

Kök pakette ayrıca kamp, sepet, hava ve gezinme bileşenleri bulunur. Bu küçük projede bütün dosyalar ayrı Gradle modüllerine bölünmemiştir; kullanılan yapı paketlere ayrılmış kademeli MVVM’dir.

## Hangileri senin yazdığın kod değil?

`.gradle`, `.gradle-user`, `.kotlin`, `.idea` ve `build` geliştirme araçlarının ayar/önbellek/çıktı klasörleridir. Silinen build çıktıları derleme sırasında yeniden oluşur. Gradle önbelleğini silmek bağımlılıkların yeniden indirilmesine neden olur. `server/node_modules` de indirilen Node.js bağımlılıklarıdır. Bunlar proje ZIP’ine alınmaz.

`gradlew`, `gradlew.bat` ve `gradle/wrapper` ise projeyi derlemek için gereken dosyalardır; korunur. `secrets` içindeki imzalama anahtarı da gelecek APK’ların aynı uygulamanın güncellemesi olarak kurulması için korunur.

## Test dosyaları neden kaldı?

Stok hesabı, kullanıcı ayrımı, harita, şifre/hesap işlemleri ve güncelleme gibi davranışları kontrol ederler. Uygulamanın ekranları bu klasörlerden oluşturulmaz. Tek seferlik tasarım ve bağlantı denemeleri kaldırılmıştır. `PlayScreenshotsInstrumentedTest` yalnızca ayrı test emülatöründen teslim görsellerini yeniden almak için kullanılan araçtır.
