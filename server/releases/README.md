# Doğrudan APK dağıtımı

Bu klasörde yalnızca güncel, imzalı `pusula.apk` ve onun `latest.json` kaydı tutulur. Dosya mevcut Render servisi üzerinden herkese açık indirilir; özel imzalama anahtarı, hizmet hesabı veya inceleme parolası eklenmez. APK içindeki Firebase istemci ayarları özel Admin anahtarı değildir.

Android kodunu ve versionCode/versionName'i güncelledikten sonra `tools/Prepare-DirectUpdate.ps1 -Offline` çalıştırılır. Betik direct APK'yı derler, Android imzasını kontrol eder ve hash/boyut/sürüm kaydını üretir. Bu iki dosyanın GitHub'a gönderilmesi mevcut Render dağıtımını yeniler. Sadece kaynak kodunu push etmek telefona güncelleme göndermez.

`release` APK/AAB Google Play hazırlığı içindir; dış güncelleyici kodu bu derlemeye dahil edilmez. `direct` APK, Play Store dışında kurulum ve uygulama içindeki indirme bağlantısı içindir. Android her iki durumda paket/sürüm/imza denetimi yapar. Doğrudan APK kurulumunda son onay kullanıcıdadır.
