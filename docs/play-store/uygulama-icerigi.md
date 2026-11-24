# Uygulama içeriği ve inceleme hazırlığı

- Reklam içeriyor mu? Hayır.
- Reklam kimliği kullanımı: Hayır; AD_ID izni veya reklam SDK'sı bulunmuyor.
- Uygulama erişimi: Giriş gerekli. Ayrı normal kullanıcı inceleme hesabı için özel erişim dosyası `secrets/play-review-access.txt` altında hazırlanır. Git'e ve paylaşım ZIP'ine eklenmez. E-posta doğrulaması bu test hesabında önceden tamamlanır; OTP gerekmez. Başlangıçta açık oturum yerine giriş ekranı gösterilir.
- Hedef kitle hazırlığı: 18 yaş ve üzeri; çocuklara yönelik pazarlama yapılmıyor. Mağaza hesabında seçilecek kitle bu metinle tutarlı tutulmalı.
- Uygulama kategorisi: Alışveriş. Haber, sağlık, finans, kredi, devlet hizmeti veya VPN uygulaması değil.
- Gerçek ödeme ve dijital ürün satışı: Yok. Siparişler eğitim amaçlı örnek akış; fiziksel ürün teslimatı yapılmaz.
- Kullanıcılar arası sohbet, herkese açık kullanıcı paylaşımı, kullanıcı değerlendirmesi, kumar, ödül/parasal yarışma, cinsel/şiddet içeriği: Yok. Yönetici katalog/veri yönetimi vardır.
- İçerik derecelendirmesi: Yukarıdaki gerçek işlevlere göre IARC anket yanıtı hazırlığı. Gerçek IARC sonucu/etiketi Play Console anketi yapılmadan uydurulmaz.
- Hassas izin: Ana ekranın isteğe bağlı hava durumu için yalnızca ACCESS_COARSE_LOCATION çalışma zamanı izni istenir. Birleşik release manifesti: INTERNET, ACCESS_COARSE_LOCATION, ACCESS_NETWORK_STATE, READ_GSERVICES ve uygulamaya özel DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION. Yaklaşık konum isteğe bağlıdır; ACCESS_FINE_LOCATION ve ACCESS_BACKGROUND_LOCATION, kamera/mikrofon/AD_ID izinleri yoktur. Release açık metin trafiğini açıkça kapatır.
- Gizlilik bağlantısı: https://pusula-hesap-servisi.onrender.com/privacy
- Hesap silme bağlantısı: https://pusula-hesap-servisi.onrender.com/delete-account

## İnceleme akışı

Uygulamayı aç → özel dosyadaki normal test hesabıyla giriş → mağaza ve ürün detayı → sepet → örnek sipariş → profil / siparişler → keşfet ve kamp detayında hava → favoriler. Mağaza görsellerinde gerçek Compose bileşenleri ve örnek ürün/sepet kayıtları kullanılır; kamp ve hava verisi izin verilen ayrı test emülatöründe servislerden okunur. Hiçbir kişisel kullanıcı hesabının ekranı kullanılmaz.

Yönetim paneli normal kullanıcıya açık değildir; gerçek uygulama sahibinin yönetici kimliği inceleme hesabı olarak paylaşılmaz. Kalıcı hesap silme testi inceleme hesabında yapılırsa yeniden test için ayrı hesap oluşturulmalıdır.

## Gerçek yayın için hesap sahibine ait adımlar

Bu ödevde uygulama yayımlanmaz. Play Console geliştirici kaydı/kimlik doğrulaması, şartların kabulü, formların gönderimi, uygulama imzalama kaydı ve Google'ın değerlendirmesi yapılmış gibi gösterilmez. Yeni kişisel hesaplarda geçerli kapalı test koşulu gerçek yayına geçiş sürecidir. Hazırlık klasörü bu işlemleri başlatmadan AAB, görseller, metinler, bağlantılar ve inceleme yönergesini sunar.

## Saklama prosedürü

Sunucu saatlik bakım ve açılışta yarım silme taleplerini yeniden dener; 24 saati dolan kimlik/durum engel kayıtlarını temizler. Ücretsiz servis uyurken işlem bir sonraki açılışa kalabilir. Özel geliştirme yedeklerini 30 gün sınırında tutmak için proje sahibi `tools/Remove-ExpiredBackups.ps1` aracını kullanır; `-WhatIf` önce hedefleri gösterir. Silinen kullanıcı verilerini eski özel yedekten geri yüklemeyin. Git ve teslim yedeği kişisel alanları anonimleştirir.

## Destekten alınan silme talebi

Kayıtlı e-posta üzerinden hesap sahipliği doğrulanır; parola istenmez. Yetkili proje sahibi, doğru UID için özel hizmet hesabıyla `node server/scripts/erase-account-data.js UID --confirm-uid=UID --verified-owner-request` çalıştırabilir. Bu araç yalnızca yerel yetkili operatör içindir, HTTP ile sunulmaz; Auth hesabı daha önce yönetici tarafından kaldırılmış olsa da ilişkili verileri aynı silme işçisiyle temizler. Başka kullanıcı kimliği veya doğrulanmamış talep için çalıştırılmaz.
