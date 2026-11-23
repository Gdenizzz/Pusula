# Pusula teslim kontrolü — 18 Kasım 2026

Kaynak: hocanın `mobil_uyg_gel_proje_isterleri.pdf` dosyası ve 17 Kasım 2026 tarihinde yapılan teknik kontroller. Proje Android içindir; iOS sürümü zorunlu bir teslim olarak değerlendirilmez.

## Tamamlananlar

- [x] Admin / User ayrımı; Authentication hesap işlemleri, yönetici ürün / kullanıcı / sipariş ekranları.
- [x] Sepet ve sipariş; admin onayında güncel fiyat / stok kontrolüyle atomik stok düşürme.
- [x] En az yedi ekran; ortak açık / koyu tema ve 22 tasarım örneğinin açık/koyu önizlemeleri.
- [x] Keşfet ekranında tek kamp kaynağı OpenStreetMap / Overpass; kamp detayında ikinci API Open-Meteo.
- [x] Pusula uygulama simgesi; uyarlanabilir ve tek renkli Android kaynakları.
- [x] Minimum API 26, compile / target API 36; sürüm 1.0.3, versionCode 5.
- [x] İmzalı release APK ve AAB oluşturuldu. APK ayrı kullanıcı veri dosyalı test emülatörüne kurulup açıldı; sertifika ve imza kontrolleri başarılı.
- [x] Android lint hata vermedi. APK'nın ZIP hizalaması ve 64-bit yerel kütüphanelerinin 16 KB LOAD hizalaması doğrulandı.
- [x] 23 Kasım: 64 Android birim, 47 Node.js ve 22 Android cihaz testi başarılı; ayrıca imzalı 1.0.2 → 1.0.3 yükseltmesinde yerel veriler korundu. Kamp / hava / güncelleme API testleri yalnızca canlı okumadır. Değişmeyen Firestore kuralı (10), JSON geri yükleme (1) ve hesap silme entegrasyon (2) kontrolleri 18 Kasım doğrulamasıdır.
- [x] 29 Firestore belgesi dışa aktarıldı: 21 ürün, 2 sipariş, 3 profil, 2 rol belgesi ve 1 denetim kaydı. Authentication'da 5 hesabın sınırlı metadatası ayrıca saklandı.
- [x] Tam özel yedek `server/.local/backups/2026-11-18/` altında; Git dışında. Paylaşım yedeğinde hesap UID'leri ve kişisel alanlar anonimleştirildi. Kullanıcı parolaları / parola özetleri ve özel anahtarlar dışa aktarılmadı.
- [x] Paylaşım JSON'u yerel `demo-pusula-restore` projesine geri yüklendi; tüm belge alanları / türleri özgün dışa aktarımla karşılaştırıldı.
- [x] Rapor mevcut kullanıcı düzeni korunarak hava durumu, simge, yedek ve test sonuçlarıyla güncellendi; 5 sayfa. ERD ve pseudocode korundu. Dosya adı `231307024.pdf`.
- [x] Kaynak kodu ve çalıştırma belgeleri güncellendi; sunum / kod açıklama rehberi hazırlandı.

- [x] ViewModel / repository ayrımı, kullanıcıya göre durum yönetimi ve oturum aboneliklerinin yaşam döngüsü düzenlendi. Sekiz yeni birim testi ve bir Activity yeniden yaratma testi geçti; ayrıntılar `docs/mimari.md`. Android kontrolleri 18 Kasım, değişmeyen sunucu / kural / yedek kontrolleri 18 Kasım 2026 tarihinde tekrar doğrulandı.

- [x] Dağıtım hazırlığı: mağaza metni, simge/tanıtım grafiği ve beş test emülatörü ekran görseli; Veri Güvenliği / içerik / inceleme yönergeleri. Ayrı normal inceleme hesabının girişi doğrulandı; bilgiler Git dışında.
- [x] Uygulamada ve webde kalıcı hesap silme; güncel giriş, açık onay, kendi hesabına bağlı verilerin silinmesi ve kısmi hataların kalıcı yeniden denenmesi. 10 kural testine ek olarak bir Firestore toplu silme ve bir gerçek emülatör Auth→HTTP silme testi geçti. Web formu parolayı yalnızca Firebase'e gönderir.

## Son kullanıcı / erişim adımları

- [ ] **Gerçek telefon üzerinde son kullanım:** Şifre sıfırlamadan sonra yeni şifreyle giriş; e-posta / ad güncelleme; hesap pasifleştirme ve yöneticiyle yeniden etkinleştirme; iki hesapta favoriler; kullanıcı siparişi → admin onayı → stok takibi. Fiziksel cihaz bağlı olmadığı ve kullanıcı parolaları bilinmediği için bu akışlar gerçek hesaplarda yapılmış gibi işaretlenmedi. Bilgisayar ekranına veya kişisel telefona erişilmedi; kullanıcı izniyle yalnızca ayrı test emülatöründe mağaza görselleri üretildi.
- [ ] **Herkese açık dosya bağlantısı:** Son teslim ZIP'i hazırlandıktan sonra Google Drive / OneDrive paylaşım erişimi doğrulanmalı. Raporun paylaşım bağlantısı alanı bu bağlantı gelene kadar beklemede kalır. Depo görünürlüğü değiştirilmez.

GitHub'da kaynak kodu, anonimleştirilmiş yedek ve rapor tutulur. İmzalama anahtarı / ayarları, hizmet hesabı anahtarı, tam kişisel yedek ve geçici emülatör dosyaları teslim paketinde bulunmaz. Google Drive / OneDrive'a yükleme, uygulama mağazasında yayınlamak anlamına gelmez.

## Bilinçli kapsam sınırları

Sipariş e-postası / SMS, uygulama kapalıyken telefon bildirimi, galeriden görsel yükleme ve GPS ile yakın alan arama PDF'de zorunlu değildir. Kayıt doğrulama / parola sıfırlama e-postaları ve uygulama içi yönetici bildirimleri mevcuttur. Sipariş PDF'si resmî fatura veya ödeme belgesi değildir.

Mağaza yayını yapılmadı. API hedefi, imzalı paket ve 16 KB teknik kontrolleri hazırlandı; gerçek Google Play yayını ayrı hesap / mağaza bilgileri ve son politika kontrolü gerektirir.

23 Kasım eki: APK güncelleme kontrolü `direct` sürümünde tamamlandı; mağaza AAB dosyası ayrı tutuldu. Yeni APK indirme sayfası: https://pusula-hesap-servisi.onrender.com/download. Mevcut 18 Kasım raporu ve teslim ZIP'i güncelleme özelliğinden önce hazırlanmıştır; son teslimde yeni sürümle eşleştirilmelidir.
