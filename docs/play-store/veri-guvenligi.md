# Veri Güvenliği beyan hazırlığı

Makine tarafından okunabilir yanıtlar `veri-guvenligi.json` dosyasındadır. Bunlar hazırlanan 1.0.8 kodunun davranışı için hazırlanmıştır; Play Console'a gönderilmemiştir. SDK veya veri davranışı değişirse beyan da değiştirilir. Formun güncel etiketleri hesap sahibi tarafından eşleştirilir.

| Veri | Toplanır | Paylaşılır | Kullanım |
| --- | --- | --- | --- |
| Ad-soyad, e-posta, Firebase kullanıcı kimliği | Evet, hesap için gerekli | Hayır; adına işleyen hizmet sağlayıcı istisnası | Hesap yönetimi, uygulama işlevi, güvenlik |
| Sipariş kalemleri ve geçmişi | Evet, kullanıcı sipariş oluşturursa | Hayır | Sipariş takibi |
| Yönetici eylem kayıtları | Evet, yönetici eylem yaparsa | Hayır | İşlev ve güvenlik |
| Yaklaşık konum | Evet, isteğe bağlı | Evet, Open-Meteo hava tahmini | Ana ekranda bölgesel hava durumu; yalnızca ekranda geçici gösterim |
| Teknik IP / bağlantı kimlikleri | Evet | Evet, ihtiyatlı teknik bağlantı beyanı | Firebase güvenliği ve harita/hava/görsel istekleri |

Kesin konum ve arka plan konumu alınmaz. Ana ekranda kullanıcı izin verirse yaklaşık konum alınır, iki ondalık basamağa yuvarlanır ve Open-Meteo’ya HTTPS ile gönderilir. Hesapla ilişkilendirilmez, Firebase/Pusula sunucusunda saklanmaz; koordinatlar önbelleğe eklenmez, tahmin ekran kapanınca temizlenir. Bu yüzden ihtiyatlı olarak isteğe bağlı toplama/paylaşma beyanı hazırlanmıştır. Kamp detayındaki enlem/boylam ise kamp alanınındır. Kart/banka verisi, cihaz fotoğrafı, rehber ve mikrofon alınmaz. Reklam/Analytics/Crashlytics SDK'sı yoktur. Firebase Authentication güvenlik için IP ve SDK istemci bilgileri işler; bu yüzden “hiç veri toplamıyor” yanıtı verilmez.

Aktarım şifrelemesi: release hesap/veri uçları HTTPS kullanır. Hesap açma yöntemi: e-posta ve şifre. Hesap silme hem uygulamada hem web kaynağında bulunur. 24 saatlik erişim engeli kimlik/durum kaydı ve 30 günlük özel geliştirme yedeği saklama sınırı gizlilik sayfasında açıklanır. Sonradan kullanıcı tarafından kaydedilen PDF'ler ve başka cihazların yerel tercihleri uzaktan temizlenemez.

İşlenen teknik veri için ihtiyatlı paylaşım yanıtı hazırlanmıştır. Platformun hizmet sağlayıcı istisnaları ve güncel SDK davranışı gerçek gönderimde tekrar doğrulanır; bu dosya otomatik olarak Google tarafından onaylandığı anlamına gelmez.

Kaynaklar:
- https://firebase.google.com/docs/android/play-data-disclosure
- https://support.google.com/googleplay/android-developer/answer/10787469
- https://support.google.com/googleplay/android-developer/answer/13327111
