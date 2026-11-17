# Pusula teslim kontrolü — 18 Kasım 2026

Kaynak: hocanın `mobil_uyg_gel_proje_isterleri.pdf` dosyası ve 17 Kasım 2026 tarihinde yapılan teknik kontroller. Proje Android içindir; iOS sürümü zorunlu bir teslim olarak değerlendirilmez.

## Tamamlananlar

- [x] Admin / User ayrımı; Authentication hesap işlemleri, yönetici ürün / kullanıcı / sipariş ekranları.
- [x] Sepet ve sipariş; admin onayında güncel fiyat / stok kontrolüyle atomik stok düşürme.
- [x] En az yedi ekran; ortak açık / koyu tema ve 22 tasarım örneğinin açık/koyu önizlemeleri.
- [x] Keşfet ekranında tek kamp kaynağı OpenStreetMap / Overpass; kamp detayında ikinci API Open-Meteo.
- [x] Pusula uygulama simgesi; uyarlanabilir ve tek renkli Android kaynakları.
- [x] Minimum API 26, compile / target API 36; sürüm 1.0.1, versionCode 3.
- [x] İmzalı release APK ve AAB oluşturuldu. APK ayrı kullanıcı veri dosyalı test emülatörüne kurulup açıldı; sertifika ve imza kontrolleri başarılı.
- [x] Android lint hata vermedi. APK'nın ZIP hizalaması ve 64-bit yerel kütüphanelerinin 16 KB LOAD hizalaması doğrulandı.
- [x] 55 Android birim, 28 Node.js, 10 Firestore kuralı, 1 dışa aktarım geri yükleme ve 16 Android cihaz testi başarılı. Son iki grupta canlı veritabanı değiştirilmedi; kamp / hava testlerinde yalnızca canlı okuma yapıldı.
- [x] 28 Firestore belgesi dışa aktarıldı: 21 ürün, 2 sipariş, 2 profil, 2 rol belgesi ve 1 denetim kaydı. Authentication'da 4 hesabın sınırlı metadatası ayrıca saklandı.
- [x] Tam özel yedek `server/.local/backups/2026-11-17/` altında; Git dışında. Paylaşım yedeğinde hesap UID'leri ve kişisel alanlar anonimleştirildi. Kullanıcı parolaları / parola özetleri ve özel anahtarlar dışa aktarılmadı.
- [x] Paylaşım JSON'u yerel `demo-pusula-restore` projesine geri yüklendi; tüm belge alanları / türleri özgün dışa aktarımla karşılaştırıldı.
- [x] Rapor mevcut kullanıcı düzeni korunarak hava durumu, simge, yedek ve test sonuçlarıyla güncellendi; 5 sayfa. ERD ve pseudocode korundu. Dosya adı `231307024.pdf`.
- [x] Kaynak kodu ve çalıştırma belgeleri güncellendi; sunum / kod açıklama rehberi hazırlandı.

- [x] ViewModel / repository ayrımı, kullanıcıya göre durum yönetimi ve oturum aboneliklerinin yaşam döngüsü düzenlendi. Sekiz yeni birim testi ve bir Activity yeniden yaratma testi geçti; ayrıntılar `docs/mimari.md`. Android kontrolleri 18 Kasım, değişmeyen sunucu / kural / yedek kontrolleri 17 Kasım 2026 tarihinde doğrulandı.

## Son kullanıcı / erişim adımları

- [ ] **Gerçek telefon üzerinde son kullanım:** Şifre sıfırlamadan sonra yeni şifreyle giriş; e-posta / ad güncelleme; hesap pasifleştirme ve yöneticiyle yeniden etkinleştirme; iki hesapta favoriler; kullanıcı siparişi → admin onayı → stok takibi. Fiziksel cihaz bağlı olmadığı ve kullanıcı parolaları bilinmediği için bu akışlar gerçek hesaplarda yapılmış gibi işaretlenmedi. Ekran erişimi veya ADB dokunma komutları kullanılmadı.
- [ ] **Herkese açık dosya bağlantısı:** Son teslim ZIP'i hazırlandıktan sonra Google Drive / OneDrive paylaşım erişimi doğrulanmalı. Raporun paylaşım bağlantısı alanı bu bağlantı gelene kadar beklemede kalır. Depo görünürlüğü değiştirilmez.

GitHub'da kaynak kodu, anonimleştirilmiş yedek ve rapor tutulur. İmzalama anahtarı / ayarları, hizmet hesabı anahtarı, tam kişisel yedek ve geçici emülatör dosyaları teslim paketinde bulunmaz. Google Drive / OneDrive'a yükleme, uygulama mağazasında yayınlamak anlamına gelmez.

## Bilinçli kapsam sınırları

Sipariş e-postası / SMS, uygulama kapalıyken telefon bildirimi, galeriden görsel yükleme ve GPS ile yakın alan arama PDF'de zorunlu değildir. Kayıt doğrulama / parola sıfırlama e-postaları ve uygulama içi yönetici bildirimleri mevcuttur. Sipariş PDF'si resmî fatura veya ödeme belgesi değildir.

Mağaza yayını yapılmadı. API hedefi, imzalı paket ve 16 KB teknik kontrolleri hazırlandı; gerçek Google Play yayını ayrı hesap / mağaza bilgileri ve son politika kontrolü gerektirir.
