# Pusula teslim kontrolü — 25 Kasım 2026

Kaynak: hocanın mobil_uyg_gel_proje_isterleri.pdf dosyası. Android Studio/Kotlin projesidir; iOS sürümü içermez. Bu liste son yerel 1.0.8 (sürüm kodu 10) içindir.

## Hazır

- [x] Yalnızca Admin ve User rolleri; ayrı satıcı hesabı yok. Admin müşteri siparişi veremez.
- [x] Hesap kaydı/girişi, e-posta doğrulama, ayrı parola sıfırlama, ad/e-posta güncelleme, pasifleştirme ve kalıcı silme.
- [x] Yönetici ürün, görsel URL’si, stok, satış durumu, kullanıcı ve sipariş yönetimi.
- [x] Sepet ve sipariş; admin onayında atomik stok düşürme, ret durumunda stok korunması.
- [x] En az yedi ekran; ürün/kamp favorileri kullanıcı UID’sine göre ayrı yerel kayıtlar.
- [x] Tek kamp veri kaynağı OpenStreetMap/Overpass; ikinci servis Open-Meteo. Kamp tahmini detayda, isteğe bağlı yaklaşık cihaz tahmini üst panelde.
- [x] Nötr açık/koyu tema, fotoğraflı başlık, Pusula simgesi, ortak geri oku ve klavye yerleşimi.
- [x] Kademeli MVVM: ViewModel, repository ve Compose sorumluluk ayrımı; ayrıntılar mimari.md.
- [x] Minimum API 26, compile/target API 36. İmzalı direct APK ve mağaza release APK/AAB 1.0.8.
- [x] APK/AAB imzası; bundletool AAB doğrulaması; APK ZIP ve 64 bit ELF 16 KB hizalaması. Release lint 0 hata, 12 mevcut uyarı.
- [x] 72 Android birim, 49 sunucu, 10 Firestore kuralı, 1 güncel JSON geri yükleme, 2 hesap silme entegrasyon testi.
- [x] Ayrı test emülatöründe imzalı 1.0.7 → 1.0.8 yükseltmesinde sepet, ürün/kamp favorileri ve tema korundu. APK açılışı doğrulandı.
- [x] Aynı emülatörde 8 yeni 1080×2160 ekran görseli; örnek ürün/sepet/favori/hava verileri. Kişisel telefon veya bilgisayar ekranı kullanılmadı.
- [x] Güncel anonim yedek: 34 Firestore belgesi, 21 ürün ve 7 hesabın sınırlı örnek metadatası. Özel anahtarlar, parolalar ve tam kişisel yedek teslim dışındadır.
- [x] Rapor, mevcut yazı tipi, başlık numaraları, iki sütun, ERD ve pseudocode korunarak 5 sayfa güncellendi.
- [x] Mağaza metni, veri güvenliği, içerik/erişim açıklamaları ve kaynak çalıştırma belgeleri hazırlandı. Google Play’e gönderim/yayın yapılmadı.

## Açık kalan kullanıcı adımları

- [ ] Gerçek telefonda son senaryolar: parola sıfırlama sonrası yeni parolayla giriş; profil güncelleme; pasifleştirme/yeniden etkinleştirme; iki hesapta favoriler; kullanıcı siparişi → admin onayı → stok kontrolü. Kullanıcı yapacağını belirtti; sonuç henüz bildirilmedi.
- [ ] Son ZIP’i OneDrive’a yükleyip erişim istemeyen paylaşım bağlantısını vermek. Bu bağlantı rapora eklenmeden paylaşım adımı tamamlanmış sayılmaz.

## Kapsam

Sipariş e-postası/SMS, uygulama kapalıyken telefon bildirimi, galeriden dosya yükleme ve konuma yakın kamp arama zorunlu eksik olarak değerlendirilmez. Ürün görselleri HTTPS URL ile yönetilir. Sipariş PDF’si resmî fatura değildir. Son telefon sonuçları ve paylaşım URL’si gelmeden rapor/paket kesin son teslim diye işaretlenmez.
