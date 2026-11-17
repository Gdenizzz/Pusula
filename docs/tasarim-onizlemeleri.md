# Android Studio tasarım önizlemeleri

Önizlemelerin tek kataloğu `app/src/main/java/com/pusula/app/PusulaPreviews.kt` dosyasıdır. Bu liste uygulamanın gezinme menüsü değildir; Android Studio'da seçilip görüntülenebilen tasarım örnekleridir.

Her örneğin aynı ekran ölçülerinde **Açık** ve **Koyu** çeşidi vardır. Android Studio'nun `uiMode` seçimi, `isSystemInDarkTheme()` üzerinden gerçek `PusulaTheme` temasına aktarılır. Uygulama içinde ise kullanıcının profilinden seçtiği tema bütün ekranlarda ortak uygulanır.

## Katalog

1. Mağaza; mağazanın küçük telefon görünümü.
2. Ürün detayı.
3. Giriş, kayıt, şifre sıfırlama, e-posta doğrulama.
4. Keşfet kamp haritası, keşfet kamp listesi, kamp alanı detayı.
5. Favorilerim.
6. Sepet ve siparişlerim.
7. Profil.
8. Yönetim paneli, yönetici kamp alanları, yönetici siparişleri, sipariş bildirimleri, yönetici profili.
9. Hava durumu ve hava durumu bağlantı hatası.
10. Ürün görselleri kataloğu.

Toplam 22 tasarım örneği, açık/koyu çiftleriyle 44 önizleme. Yönetici ürün / üye düzenleme formları ve hesap ayarları gibi bütün alt pencereleri kapsayan bir ekran envanteri değildir.

## Görüntüleme

Android Studio'da `PusulaPreviews.kt` dosyasını açıp **Split** veya **Design** görünümünü seçin. **Build & Refresh** ile önizlemeleri yenileyin. Sayfa / grup seçicisinden `04 · Kamp alanları` grubunu ya da `Keşfet – Kamp haritası`, `Keşfet – Kamp listesi`, `Kamp alanı detayı` örneklerinden birini seçin. Listeyi önceki açık dosyadan görüntülemek yerine bu katalog dosyasını kullanın.

## Veriler ve harita

`PreviewFixtures` yalnızca örnek veriler içerir. Önizlemeler Firebase kontrolcüleri oluşturmaz, hesap açmaz, veri kaydetmez veya canlı hava durumu istemez. Normal uygulama akışında bu örnekler veri hatalarının yerine geçirilmez.

Android Studio'nun Layoutlib önizlemesi WebView haritasını çalıştıramaz. `LocalInspectionMode` açıkken bunun yerine yerel il geometrisinden türetilmiş, açıkça etiketli bir harita çizimi gösterilir. Kaynak mevcut `turkey_provinces.geojson` dosyasıdır: geoBoundaries / OpenStreetMap (2021), CC BY-SA 2.0. `preview_turkey_provinces.xml` bu geometrinin sadeleştirilmiş türevidir. Örnek işaretler gerçek kamp kaydı olarak sunulmaz.

Normal uygulamada aynı ekran canlı Leaflet / WebView haritasını ve gerçek kamp kaynağını kullanmaya devam eder. Haritanın etkileşimi ve API sonuçları emülatörde uygulama çalıştırılarak kontrol edilmelidir.

Mağaza, keşfet, kamp detayı, favoriler, sepet, profil, hesap özeti, sipariş kartı ve yönetici bileşenleri uygulamayla paylaşılır; önizleme için ayrı bir uygulama tasarımı oluşturulmaz.
