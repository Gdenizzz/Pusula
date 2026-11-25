# APK güncellemesi hazırlama

Güncel yerel sürüm 1.0.8 (sürüm kodu 10). Telefon için direct APK, Google Play için release AAB kullanılır. Mağaza sürümü dış APK güncelleyicisi içermez.

## Yeni sürüm adımları

1. `app/build.gradle.kts` içinde versionCode’u artır, versionName’i güncelle.
2. `tools/Prepare-DirectUpdate.ps1` komutunu çalıştır. Mevcut imzalama kimliği korunur.
3. Betik APK’yı `server/releases/pusula.apk`, sürüm bilgisini `server/releases/latest.json` olarak hazırlar.
4. Yerel paketi telefona aktararak mevcut uygulamayı silmeden güncelle ve test et.
5. Kullanıcı açıkça istediğinde commit/push yapılır. Mevcut Render servisi yeni dosyaları yayımlar; uygulama bu sürümü açılışta veya profilden kontrol eder.

```powershell
./tools/Prepare-DirectUpdate.ps1 -Offline
```

`secrets` klasöründeki imzalama anahtarını değiştirme veya silme. Farklı imzalı debug APK, telefondaki imzalı direct APK’nın üzerine kurulamaz.

## Mağaza paketi

```powershell
./tools/Build-Release.ps1 -Offline
```

AAB telefona doğrudan kurulmaz. Google Play hazırlığında kullanılır. Hazırlanan dosya Play Console’a gönderilmiş veya yayımlanmış sayılmaz.

## Son doğrulama

1.0.7 → 1.0.8 imzalı yükseltmesi ayrı test emülatöründe sınandı; sepet, ürün/kamp favorileri ve tema korundu. Güncel sürümün imza ve paket doğrulamaları tamamlanmıştır. Fiziksel telefon senaryoları ve herkese açık OneDrive bağlantısı kullanıcı sonucunu bekler.

GitHub main dalına gönderilen `server/releases` dosyaları Render dağıtımıyla yayımlanır. Yayımlanan sürüm uygulamanın güncelleme denetiminden kontrol edilebilir.
