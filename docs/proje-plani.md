# Pusula proje planı

Bu belge ilk kapsam taslağıdır. Güncel gerçek veri yapısı ve hesap yönetimi akışı `veri-modeli.md` dosyasındadır. Admin servisinin canlı kurulum durumu için `../server/README.md` kullanılmalıdır.

## Kapsam

İlk sürümde Türkiye'deki seçilmiş kamp alanları ve kamp malzemeleri sunulacak. Siparişler admin onayına gönderilecek. Gerçek kart ödemesi ödevin mevcut kapsamında bulunmuyor.

Kamp alanlarının açıklamaları ve olanakları doğrulanmış kaynaklardan hazırlanacak. Harita üzerinde bir yerin bulunması, orada kamp yapmaya izin verildiği anlamına gelmez. Veri kaynağı ve doğrulama tarihi kamp alanı kaydında saklanacak.

## Ekranlar

| Ekran | İşlev |
| --- | --- |
| Giriş | E-posta ve şifreyle giriş |
| Kayıt | Ad, soyad, e-posta ve şifreyle hesap oluşturma |
| Şifre sıfırlama | Sıfırlama e-postası gönderme |
| Mağaza | Satıştaki ürünleri listeleme ve kategoriye göre filtreleme |
| Ürün detayı | Fotoğraf, açıklama, fiyat, stok ve sepete ekleme |
| Sepet | Adet değiştirme, ürün çıkarma ve toplam tutar |
| Siparişlerim | Kullanıcının kendi siparişleri ve durumları |
| Kamp alanları | Alanları listeleme ve ile göre filtreleme |
| Kamp alanı detayı | Açıklama, olanaklar ve kaynak bilgisi |
| Harita | Seçilen kamp alanının konumu; harita servisi |
| Hava durumu | Seçilen alanın koordinatlarına göre hava tahmini; hava servisi |
| Profil | Bilgi güncelleme, şifre sıfırlama, çıkış ve hesap pasifleştirme |
| Admin ürünleri | Ürün, fotoğraf, stok ve satış durumu yönetimi |
| Admin kullanıcıları | Kullanıcıları listeleme, güncelleme, dondurma ve silme |
| Admin siparişleri | Tüm siparişleri listeleme ve onaylama |

Normal kullanıcı gezinmesi: Mağaza, Keşfet, Favoriler, Sepet ve Profil. Siparişlerim profil içindedir. Yönetici doğrudan ayrı yönetim menüsüne girer ve alışveriş yapmaz. Admin ekranları yalnızca yetkili hesaplara açılacak; yetki kontrolü sunucu tarafında da uygulanacak.

## Veri modeli taslağı

| Koleksiyon | Temel alanlar |
| --- | --- |
| users | uid, firstName, lastName, email, role, status, createdAt |
| products | id, name, description, category, priceKurus, stock, imageUrls, isOnSale |
| campsites | id, name, city, description, latitude, longitude, facilities, sourceUrl, verifiedAt |
| users/{uid}/cartItems | productId, quantity |
| orders | id, userId, items, totalKurus, status, createdAt, approvedAt |

Sipariş kalemlerinde ürün kimliği, sipariş anındaki ürün adı, birim fiyat ve adet saklanacak. Fiyatlar kayan nokta hatalarını önlemek için tam sayı kuruş olarak tutulacak. Şifreler Firestore'a yazılmayacak; Firebase Authentication tarafından yönetilecek.

## İş kuralları

- Yeni kayıtların rolü User olacak. Kullanıcı kendi rolünü Admin yapamayacak.
- Kullanıcı yalnızca kendi sepetini, profilini ve siparişlerini okuyabilecek. Ürün ve kamp alanı okuma yetkileri ayrıca tanımlanacak.
- Pasifleştirilmiş hesapların korunan verilere erişimi sunucuda engellenecek.
- Adminin başka kullanıcıların Authentication hesaplarını silmesi gibi ayrıcalıklı işlemler güvenilir backend üzerinden yapılacak. Yönetici anahtarları Android uygulamasına konulmayacak.
- Sipariş oluşturulurken fiyatlar ve stok güvenilir backend tarafından yeniden kontrol edilecek; stok azaltma ve sipariş kaydı atomik işlemle gerçekleştirilecek.
- Sipariş durumları başlangıçta pending ve approved olacak. İptal/iade politikası eklenirse stok iadesi kuralları birlikte tanımlanacak.
- Satışa kapalı veya stoku tükenen ürün sipariş edilemeyecek.
- Hava tahmini alınamazsa anlaşılır hata ve yeniden deneme seçeneği gösterilecek.

## Ödev doğrulama listesi

- Admin ve User hesap işlemleri.
- Ürün ve fotoğraf ekleme, güncelleme ve silme.
- Kullanıcı yönetimi ve sipariş onayı.
- Sepet ve stok kontrolü.
- En az yedi farklı ekran.
- İki farklı ekranda iki farklı web API.
- NoSQL veritabanında ekleme, okuma, güncelleme ve silme.
- Veri miktarı maddesini karşılamak için en az 10 ürün ve 10 test kullanıcısı hedefi.
- ERD ve akış diyagramı veya pseudocode.
- Verilen Word şablonunda 4–6 sayfalık rapor.
- Kaynak kodu, veritabanı yedeği ve raporun teslim paketi.
- GitHub paylaşımı ve erişilebilir indirme bağlantısı.
- Canlı sunum ve kod açıklama hazırlığı.

## Kalan işler

- Admin servisi ve canlı Firestore kuralları 12 Kasım 2026 tarihinde yapılandırıldı. Uygulama içindeki canlı admin/kullanıcı akışları ayrıca denenmeli.
- Hava durumu API entegrasyonu 13 Kasım 2026 tarihinde tamamlandı: Keşfet ekranında kamp API'si, kamp detayında Open-Meteo kullanılır. Güncel teslim kontrolü `teslim-kontrol-listesi.md` dosyasındadır.
- Veritabanındaki gerçek kayıt sayıları kontrol edilmeli; uygun dışa aktarma/yedek hazırlanmalı.
- Word şablonunda 4–6 sayfalık rapor hazırlanmalı; `veri-modeli.md` içindeki ERD ve akış rapora aktarılmalı.
- Teslim paketi, erişilebilir indirme bağlantısı ve son GitHub paylaşımı hazırlanmalı.
- İmzalama/yayın hazırlığı ve canlı sunum senaryoları tamamlanmalı.
