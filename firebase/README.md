# Pusula Firebase yapısı

- Authentication: e-posta/şifre kaydı ve girişi, e-posta doğrulama, şifre sıfırlama, ad-soyad güncelleme ve yeni e-postayı doğrulayarak adres değiştirme.
- `products`: ortak ürünler; admin CRUD, fiyat, stok ve satış durumu.
- `orders`: kullanıcının kendi siparişleri; admin tümünü görür ve onaylar/reddeder. Onayda stok atomik olarak düşer.
- `admins/{uid}`: ilk yönetici bu belgeye `enabled: true` yazılarak Firebase Console’dan atanır. Mobil uygulama kendine yetki veremez.
- `users/{uid}`: sunucunun yazdığı ad, e-posta, doğrulama ve aktif/pasif/silinmiş hesap durumu. Mobil istemci durum alanını değiştiremez.
- `adminAudit`: hesap yönetimi işlem geçmişi; sunucu yazar, admin okur.

Güncel `firestore.rules` yayımlanmadan yeni APK’nın hesap durumu okuması çalışmaz. Firebase Console’da Firestore → Rules bölümünden dosyanın tamamı yayımlanabilir; veya hizmet hesabının yetkisi varsa sunucunun PublishRules seçeneği kullanılabilir. Servis kurulumu ve sınırları için `../server/README.md` dosyasına bakın.

`firestore.rules` ve `firestore.indexes.json` veritabanının güvenlik ve indeks ayarlarıdır; veri yedeği değildir. Hazırlanan veri yedeği `export/firestore.json` dosyasındadır. Bu dosya gerçek veritabanının 25 Kasım 2026 tarihli, kişisel bilgileri anonimleştirilmiş JSON kopyasıdır. `export/authentication-demo.json` örnek hesap metadatasını içerir; hesap parolalarını veya parola özetlerini içermez ve tek başına giriş yapılabilen hesapları geri yüklemez. Geri yükleme adımları `export/README.md` dosyasında açıklanmıştır. Hizmet hesabı anahtarı ve parolalar teslim paketine eklenmez.
