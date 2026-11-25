# Pusula Google Play hazırlık paketi

Amaç: ders isterindeki “Google Play Store'a yüklemeye hazır hale getirmek”. Uygulama Play Console'a gönderilmemiş ve yayımlanmamıştır. Mimari açıklaması `../mimari.md` içindedir.

## Hazır içerik

- İmzalı 1.0.8 APK/AAB; API 36 hedefi; 16 KB teknik hizalama ve lint kontrolleri.
- `magaza-metni-tr.md`: ad, kısa/tam Türkçe açıklama ve kategori.
- `veri-guvenligi.json` ve `.md`: veri türü/amaç/şifreleme/silme yanıt hazırlığı.
- `uygulama-icerigi.md`: reklam, erişim, hedef kitle, IARC ve izin açıklamaları.
- `assets/`: 512×512 mağaza simgesi, 1024×500 tanıtım grafiği ve ayrı test emülatöründen sekiz gerçek uygulama bileşeni ekran görüntüsü. Ürün/sepet/favori ve hava verileri örnektir; gerçek kullanıcı verisi kullanılmaz.
- Gizlilik: https://pusula-hesap-servisi.onrender.com/privacy
- Uygulama dışından hesap silme: https://pusula-hesap-servisi.onrender.com/delete-account
- Uygulama içinden kalıcı silme: Profil → Hesap ayarları → Hesabımı kalıcı olarak sil. Pasifleştirme ayrı olarak korunur.
- İnceleme hesabı bilgileri yalnızca özel `secrets/play-review-access.txt` dosyasında; paylaşım paketine veya Git'e eklenmez.

## Doğrulama sınırı

Bu klasör teknik ve içerik hazırlığıdır; Google tarafından verilmiş kabul/uygunluk sertifikası değildir. Gerçek yayında Play Console'un güncel form soruları, uygulama kimliğinin kullanılabilirliği, geliştirici kimliği ve inceleme sonucu hesap sahibi tarafından tamamlanır. Mevcut API kaynaklarının eğitim amaçlı kullanım şartları korunur. Ücretli ticari modele geçilirse ödeme ve sağlayıcı lisansları yeniden değerlendirilir.

Kaynaklar: [Dağıtım](https://developer.android.com/studio/publish), [Görsel kuralları](https://support.google.com/googleplay/android-developer/answer/9866151), [Veri Güvenliği](https://support.google.com/googleplay/android-developer/answer/10787469), [Hesap silme](https://support.google.com/googleplay/android-developer/answer/13327111).

Mağaza paketi `release` derlemesinden oluşturulur. Play Store dışında APK güncellemesi sunan `direct` derlemesi ayrı tutulur; dış sürüm kontrolü/indirme kodu release AAB içinde bulunmaz.

## 1.0.8 son kontrolü — 25 Kasım 2026

AAB, AGP’nin bundletool aracıyla doğrulandı; APK/AAB aynı imza kimliğini kullanır. Release lint 0 hata ve 12 mevcut uyarıdır. 64 bit yerel kütüphanelerin 16 KB LOAD hizalaması ve APK ZIP hizalaması kontrol edildi. Yeni telefon güncellemesi direct APK, mağaza dosyası dış güncelleyici içermeyen release AAB’dir. Sürüm 1.0.8 paketleri hazırlandı; Google Play’e yayın yapılmadı.

API 36 hedefi, 25 Kasım 2026 tarihinde kontrol edilen [Google Play hedef API şartını](https://support.google.com/googleplay/android-developer/answer/11926878) karşılar. [16 KB Android teknik rehberi](https://developer.android.com/guide/practices/page-sizes) doğrultusunda teknik hizalama kontrolleri yapılmıştır. Bunlar Play Console gönderimi veya Google kabulü değildir. Son fiziksel telefon kontrolü ve paylaşım bağlantısı beklemektedir.
