# Pusula sürüm güncellemeleri

## APK ile kurulan uygulama

1. Bu özelliği ilk kez almak için imzalı **1.0.3 direct APK** bir defa kurulur.
2. Uygulama açıldığında mevcut Render servisinden sürüm kaydı arka planda alınır. Profilde ayrıca **Güncellemeleri kontrol et** düğmesi bulunur.
3. Sürüm kodu daha yüksek, Android sürümü uygun ve kurulum imzası aynıysa yeni sürüm iletişim kutusu gösterilir. **Daha sonra** ile kapatılabilir.
4. **Güncellemeyi indir** güvenilir HTTPS indirme bağlantısını tarayıcıda açar. Android kurulum için kullanıcı onayı ister. Uygulama kendine kurulum izni istemez ve sessiz kurulum yapmaz.
5. Aynı paket adı/imza ve daha yüksek sürüm koduyla mevcut uygulamanın üzerine kurulur. Uygulamayı kaldırmak gerekmez. Eski debug kurulumunun imzası farklıysa kaldırmadan önce geçiş planlanır; kaldırma yerel verileri silebilir.

İlk özelliğin bulunduğu APK kurulmadan önceki 1.0.2, henüz güncelleme ekranına sahip değildir. 1.0.3 kurulduğunda sonraki sürümlerde bu akış kullanılabilir. Otomatik kontrol ağ hatasında giriş veya alışverişi engellemez; elle kontrol hata mesajı ve yeniden deneme sağlar. Uygulama kapalıyken telefon bildirimi gönderilmez; kontrol uygulama açılışında ve profil düğmesindedir.

İndirme sayfası: https://pusula-hesap-servisi.onrender.com/download

## Yeni sürüm hazırlama

- Android kodunu değiştir; `app/build.gradle.kts` içinde `versionCode` değerini artır ve `versionName` değerini güncelle.
- `tools/Prepare-DirectUpdate.ps1 -Offline` çalıştır. Güncel açıklamalar `-ReleaseNotes` dizisiyle verilebilir.
- Betik direct APK'yı oluşturur, imzasını ve paketini doğrular; `server/releases/pusula.apk` ile `latest.json` kaydını hazırlar. Anahtar değiştirilmesine veya sürüm düşürmeye izin vermez. APK değiştiyse aynı sürüm koduyla tekrar dağıtmayı reddeder.
- Kaynak değişiklikleri ve bu iki dağıtım dosyasını gözden geçirip GitHub'a gönder. Mevcut Render servisi yeni dağıtımı alır. Kaynak kodunu tek başına push etmek yeni APK oluşturmaz; bu hazırlama adımı gerekir.
- Özel anahtarlar, parolalar ve inceleme hesabı dosyaları Git/indirme paketine eklenmez. Android kaynaklarının SHA-256 özeti, APK hash/boyut bilgisi ve imza sertifikasının genel özeti sürüm kaydındadır.

Sunucu her açılışta dosya boyutunu ve SHA-256 özetini doğrular; yalnızca doğruladığı APK baytlarını sunar. Kesilen indirmeler için HTTP Range desteği vardır. Bozuk/eksik güncelleme dosyası diğer hesap/kamp servislerini durdurmaz. Android ayrıca kurulum sırasında gerçek APK imzasını denetler.

## Google Play hazırlığı

`direct` ve `debug` derlemelerinde dış güncelleme özelliği bulunur. `release` APK/AAB derlemesine bu ağ/indirme kodu dahil edilmez; Google Play dağıtımı kendi güncelleme yöntemini kullanır. Mağaza için AAB hazırlığı korunmuştur. Uygulama Google Play'e gönderilmemiştir.

## Mimari

`AppUpdateRepository → AppUpdateViewModel → AppUpdatePrompt / AppUpdateStatus`. Arayüz ağ işlemi yapmaz; repository IO iş parçacığında zaman aşımı ve yanıt boyutu sınırıyla çalışır. ViewModel Activity yaşam döngüsü boyunca durumu korur. Sürüm, hedef Android, paket adı, imza ve güvenilir bağlantı kontrolleri saf işlevlerle test edilir. Hesap kimliği veya parola güncelleme kontrolüne gönderilmez.

Kaynaklar: [Android uygulama güncellemeleri](https://developer.android.com/google/play/app-updates), [Google Play dış güncelleme kuralı](https://support.google.com/googleplay/android-developer/answer/16559646).

## Doğrulama — 23 Kasım 2026

64 Android birim testi, 47 Node.js testi ve yalnızca ayrı test emülatöründe 22 Android cihaz testi geçti. Son grupta profil düğmesinden canlı sürüm kontrolü, ağ hatasında yeniden deneme ve güncelleme uyarısını kapatıp tekrar açma kontrol edildi. Gerçek 1.0.2 APK kaldırılmadan 1.0.3 üzerine kuruldu; test sepeti, favoriler ve tema korundu. Kişisel telefon veya bilgisayar ekranına erişilmedi.

Mevcut Render servisinden APK'nın tamamı indirilip SHA-256 ve boyutuyla karşılaştırıldı; kısmi indirme ve eski dosyadan kalan parçayı yeniden başlatma kontrolleri geçti. İmza ve 16 KB ZIP hizalaması doğrulandı. Release AAB'nin DEX dosyalarında dış güncelleme repository/URL kodunun bulunmadığı ve iki dağıtımda da paket kurma izni istenmediği kontrol edildi.

Bu özellik 1.0.3 APK'nın bir defa kurulmasını gerektirir. 1.0.3 güncel olduğu sürece yeni sürüm uyarısı çıkmaz. Sonraki APK'lar daha yüksek sürüm koduyla hazırlanıp mevcut sunucuda yayımlandığında uyarı görünür. 18 Kasım tarihli rapor ve teslim ZIP'i bu ek özelliğin öncesine aittir; bu adımda raporun onaylanmış düzeni değiştirilmedi.

## Test kaynakları — 24 Kasım 2026

Güncelleme akışına özel iki cihaz testi standart androidTestDebug kaynak grubundadır. direct test derlemesi aynı kaynak grubunu kullanır; release test derlemesi bu sınıfları içermez. Böylece dış güncelleme kodunu içermeyen mağaza sürümünde UpdateManifest / AppUpdateViewModel için çözümlenemeyen başvuru hataları oluşmaz. Üç varyantın cihaz testi Kotlin derlemesi ve 64 birim testinin mevcut başarılı sonucu doğrulandı. Gradle kaynak grubu değişikliklerinden sonra Android Studio'da File → Sync Project with Gradle Files çalıştırılmalıdır.

## Android Studio kaynak düzeni — 24 Kasım 2026

Güncelleme kodu standart app/src/debug/java/com/pusula/app/updates klasöründedir. direct sürümü aynı kodu derler; release sürümü kendi sade arayüzünü kullanır. Güncelleme cihaz testleri androidTestDebug altında bulunur ve yalnızca debug/direct sürümlerine eklenir. Böylece mağaza testlerinde olmayan sınıflara erişilmez. Gradle ayarları değiştiğinde Android Studio’da File → Sync Project with Gradle Files çalıştırılmalıdır.

24 Kasım: İmzalı telefon paketi 1.0.4 (sürüm kodu 6) olarak hazırlandı. Dağıtım betiği kaynak klasörü taşımasından kalan artımlı Kotlin önbelleklerini kullanmadan derleme yapar. Yerel APK ve sürüm kaydı commit ile tutulur; GitHub’a push işlemi yapılmadan Render’daki indirme güncellenmez.

## 1.0.5 — 24 Kasım 2026

Hava kartı, uygulama temasına göre sistem simgeleri ve IME boşlukları düzeltildi. 68 birim testi ve 12 hedefli cihaz testi (iki arayüz, dört yerel hava durum yönetimi, altı kamp hava testi) başarılı. Arayüz testleri ayrıca 1080×2400 telefon görünümünde tekrar geçti. Açık/koyu kart görselleri, durum çubuğu simge kontrastı ve klavye üst sınırı yalnızca ayrı test emülatöründe kontrol edildi. Android lint: 0 hata, 12 mevcut uyarı. İmzalı direct APK aynı sertifikayla sürüm kodu 7 olarak hazırlandı. İnceleme/test parolaları APK ve Git dışında tutulur.

## 1.0.6 doğrulaması — 24 Kasım 2026

72 Android birim testi ve 49 Node.js testi geçti. Ayrı test emülatöründe sekiz hedefli cihaz testi; ürün kalbine dokunmanın kartı açmaması, favorinin yeniden yüklenmesi, ürün/kamp seçenekleri, hesap temizliği, üst panel hava göstergesi, açık/koyu sistem simgeleri ve klavye yerleşimini kapsar. Son dosya taşımasından sonra ürün favorisi ve hesap temizliği iki testi yeniden geçti. Debug APK, release Kotlin ve imzalı direct derlemeleri başarılıdır; lint sıfır hata ve 12 mevcut uyarıdır. Görseller yalnızca ayrı test emülatöründe örnek verilerle incelendi.

Firebase e-posta ayarları API geri okumasıyla Türkçe dil / Pusula gönderen adı olarak doğrulandı. Özel HTML/logo gövdesi etkin diye işaretlenmedi; sağlayıcının kısıtı server/mail/README.md içindedir. Kimseye test e-postası gönderilmedi, yeni hizmet/ücretli plan eklenmedi. İmzalı APK önceki sürümün aynı sertifikasıyla sürüm kodu 8 olarak hazırlanmıştır.

## 1.0.7 doğrulaması — 24 Kasım 2026

Keşfet'te harita ilk içeriktir; kaynak ve tarih açıklamaları bilgi düğmesindedir. Filtreler, araçlar ve görünür küçük lisans atıfları korunmuştur. Ürün/kamp kartlarında dolu kırmızı kalp ve kısa geçiş, ortak yüzey/menü renkleri ve sade mağaza başlığı uygulanmıştır. 72 birim testi, yedi hedefli cihaz testi ve son tam ekran düzeltmesinden sonra iki harita/mağaza testi geçti. Tam ekran haritanın alanı doldurması ve koyu temada sistem simgelerinin okunması ayrı test emülatöründe incelendi. Release Kotlin derlemesi ve lint geçti; lint sıfır hata/12 mevcut uyarıdır. Yeni servis, veri kaynağı veya izin eklenmedi. Dağıtım paketi aynı imza ile sürüm kodu 9 olarak hazırlanır. Fiziksel telefonun son kullanıcı kontrolü ayrıca yapılmalıdır.
