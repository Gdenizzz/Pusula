# Kamp alanı hava durumu

Keşfet, harita veya favorilerden bir kamp alanının detayına girildiğinde alanın **kendi koordinatları** Open-Meteo Forecast API'ye gönderilir. Yönetici kamp detayında da aynı kart kullanılır. Cihazın konum izni gerekmez; kullanıcının hesabı ve konumu bu servise gönderilmez.

- Güncel model tahmini: sıcaklık, hissedilen sıcaklık, hava koşulu, rüzgâr ve yağış.
- Üç günlük tahmin: en düşük / en yüksek sıcaklık, yağış olasılığı, en yüksek rüzgâr.
- Türkiye saati (`Europe/Istanbul`), °C, km/sa ve mm açıkça istenir.
- Koordinat geçersizse başka bir ilin tahmini gösterilmez. Eksik sayılar sıfıra çevrilmez.
- Ağ ve JSON işlemleri IO iş parçacığında yapılır; yükleme, hata ve yeniden deneme durumları vardır.
- Başarılı sonuçlar konuma göre en fazla 24 kayıt ve 15 dakika bellek önbelleğinde tutulur. Yenileme başarısızsa yalnızca aynı konumun son başarılı sonucu, uyarı ve tahmin saatiyle gösterilebilir. Uygulama kapanınca hava tahmini önbelleği temizlenir.
- Süre sınırı 10 saniye bağlantı / 10 saniye okuma; yanıt boyutu en fazla 256 KB'dir. Başka hava durumu sağlayıcısına veya sahte veriye dönüş yapılmaz.

Kamp alanı verisinin tek kaynağı Overpass / OpenStreetMap olarak kalır. Hava durumu, kamp detay sayfasındaki **ikinci ve ayrı web API entegrasyonudur**; mevcut Pusula sunucusuna ek bir sunucu kurulmaz, API anahtarı eklenmez.

Kaynak ve atıf: [Open-Meteo](https://open-meteo.com/), [Forecast API belgeleri](https://open-meteo.com/en/docs). Ücretsiz uç noktanın ticari olmayan kullanım şartları ve kotaları geçerlidir. Uygulamada kaynak bağlantısı bulunur. Veriler koordinata dayalı model tahminidir; istasyon ölçümü veya kamp güvenliği garantisi olarak sunulmaz.

## Doğrulama

`testDebugUnitTest` içinde koordinat doğrulama, WMO hava kodları, konuma göre önbellek ayrımı, süre dolması, başarısız yenilemede kaydın korunması ve iptal akışı test edilir.

`CampWeatherInstrumentedTest` Android JSON ayrıştırıcısıyla birimleri, eksik metrikleri, günlük dizi tutarlılığını ve Türkiye tarih dönüşümünü doğrular. Canlı API testi normalde atlanır; açıkça `liveWeatherProbe=true` verilirse çalışır.

Android Studio tasarım önizlemeleri `PusulaPreviews.kt` dosyasındadır; örnek veriler yalnızca önizlemede kullanılır.

### Son kontrol — 13 Kasım 2026

- Debug APK derlemesi başarılı; güncel APK emülatöre kuruldu.
- 47 Android birim testi başarılı (6 yeni hava durumu testi dahil).
- Android lint hata vermedi; depoda toplam 12 uyarı raporlandı.
- Emülatörde 5 JSON / birim / tarih doğrulaması ve 1 gerçek Open-Meteo isteği olmak üzere 6 hava durumu cihaz testi başarılı.
- Canlı yanıtta `Europe/Istanbul`, °C, km/h ve 3 günlük tahmin doğrulandı.

Gradle'ın çevrimdışı bağlı cihaz testi için eksik UTP eklentisi nedeniyle derlenmiş test APK'sı doğrudan AndroidJUnitRunner ile çalıştırıldı:

```text
adb shell am instrument -w -e class com.pusula.app.CampWeatherInstrumentedTest -e liveWeatherProbe true com.pusula.app.test/androidx.test.runner.AndroidJUnitRunner
```

Bu kontroller ekran görüntüsü veya masaüstü kontrolü kullanmadı. Uçtan uca görsel kullanıcı etkileşimi testi olarak değerlendirilmez.

## Ana ekranda bulunduğun yer — 24 Kasım 2026

Mağaza ana ekranında ayrı ve kısa hava kartı vardır. Kullanıcı Konumumu kullan düğmesine bastığında yalnızca yaklaşık konum izni istenir. İzin yoksa otomatik konum isteği/ağ çağrısı yapılmaz; izin verilmişse ana ekran yeniden açıldığında güncel bölge kontrol edilir. İzin verilmezse diğer özellikler kullanılabilir. Konum hizmeti kapalıysa, 15 saniyede konum alınamazsa veya tahmin yüklenemezse açıklama ve yeniden deneme gösterilir. Ayarlardan izin iptali dönüşte kontrol edilir.

LocationManager ağ/fused sağlayıcılarından en fazla 10 dakikalık geçerli konum kullanılır; yoksa tek sonuç beklenir. Koordinat iki ondalık basamağa yuvarlanır. Ekrandan ayrılınca veya uygulama arka plana geçince istek iptal edilir ve dinleyici kaldırılır. Yeni konum isteğinde eski bölgenin kartı temizlenir; hata olduğunda başka bölgenin tahmini gösterilmez. Konum hesabın kayıtlı adresinden alınmaz ve hiçbir hesaba kaydedilmez.

Akış: DeviceLocationRepository → LocalWeatherViewModel → LocalWeatherCard; tahmin için mevcut CampWeatherRepository/Open-Meteo kullanılır. Kamp hava durumu üç günlük ayrıntılarıyla yalnızca kamp detayında kalır. Ana ekran için açık/koyu ve izin isteyen durum önizlemeleri eklenmiştir.

### Konum özelliğinin doğrulaması — 24 Kasım 2026

68 birim testi geçti. Ayrı test emülatöründe dört yeni durum yönetimi testi, yaklaşık konum izni reddi ve Android LocationManager’a enjekte edilen deneme koordinatlarından bölgesel konum alma testi başarılıdır. Kamp hava durumu için altı mevcut cihaz testi de canlı Open-Meteo isteği dahil tekrar geçti (toplam 12 hedefli cihaz testi). Konum testi gerçek kullanıcının veya telefonun konumunu almadı. Debug APK/test APK ve release Kotlin derlemeleri başarılıdır. Kaynak ve imzalı APK sürümü 1.0.4 olarak hazırlandı. Sürüm kaydıyla APK GitHub’a push edilene kadar mevcut Render indirmesi 1.0.3 olarak kalır.

### 1.0.5 görünüm düzenlemesi

Ana ekran kartındaki uzun açıklama ve büyük yenileme düğmesi, kısa kaynak/saat satırı ve simge düğmesiyle değiştirildi. Hava simgesi, sıcaklık, durum ve iki ayrı rüzgâr/yağış alanı gösterilir. Tüm sayılar Türkçe ondalık biçimindedir. Konum izin ve veri kullanım davranışı değişmedi.

### 1.0.6 üst panel yerleşimi

Ana sayfadaki büyük kart kaldırıldı. Kullanıcının yaklaşık bölgesi için sıcaklık, hava simgesi ve kısa durum üst çubuğun sağında gösterilir. Göstergeye dokunmak konum izni, hata ve yenileme işlemlerini açar. Giriş formunda ayrı bir hava kartı bulunmaz. Kamp detayındaki tahmin her zaman kampın koordinatlarıyla çalışır. Yeni kod ui/weather altında toplandı. Konum izinleri ve saklama davranışı değişmedi.
