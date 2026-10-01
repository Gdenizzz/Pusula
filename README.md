# Pusula

Kamp malzemeleri satış ve kamp alanı rehberi mobil uygulaması.

Kullanıcılar kamp malzemelerini inceleyebilir, sepete ekleyebilir ve sipariş verebilir. Kamp alanlarının konumlarını, olanaklarını ve bölgeye ait hava tahminlerini görüntüleyebilir.

## Geliştirme durumu

Kotlin ve Jetpack Compose Android projesi oluşturuldu. Örnek verilerle mağaza, arama, kategori filtreleri, ürün detayı, stok sınırı olan sepet, kamp alanı listesi, kamp alanı detayı ve açık/koyu tema bulunmaktadır. Bu klasör mevcut C# masaüstü uygulamasından ayrı tutulur.

Firebase Android yapılandırması, Authentication ve Firestore SDK bağımlılıkları eklendi. Profil bölümünde Firebase Authentication ile kayıt, giriş, ad soyad güncelleme, şifre sıfırlama ve çıkış işlemleri eklendi. Firestore veritabanı ve erişim kuralları kuruldu. Mağaza buluttaki ürünleri okur. Admin hesabında örnek ürün yükleme, ürün ekleme, fiyat ve stok düzenleme, satışa açma/kapatma ve onaylı silme bulunur. Ürün fotoğrafları, admin kullanıcı yönetimi, kullanıcı profili belgeleri, hesap pasifleştirme, e-posta değiştirme, siparişler, gerçek kamp alanları, harita ve hava tahmini henüz eklenmedi. Sepet, kamp favorileri ve tema tercihi telefonda yerel olarak saklanır. Kamp alanlarında şehir, metin ve favori filtreleri bulunur. Kamp kayıtları örnektir.

## Android Studio ile açma

Android Studio'da Open ile bu README'nin bulunduğu Pusula klasörünü seçin. Gradle JDK olarak bilgisayardaki `C:\Program Files\Java\jdk-23` yolunu kullanın. Proje Gradle 8.11.1 kullanır; Android Studio ile gelen Java 25 bu Gradle sürümü için uygun değildir.

Gradle eşitlemesi tamamlandığında bir emülatör veya USB hata ayıklama açık Android cihaz seçip Run düğmesine basın.

Derleme: `gradlew.bat assembleDebug`. Birim testleri: `gradlew.bat testDebugUnitTest`.

## Teknolojiler

- Android Studio ve Kotlin.
- Jetpack Compose ile arayüz.
- Firebase Authentication ile hesap işlemleri.
- Cloud Firestore ile kullanıcı, ürün, kamp alanı ve sipariş verileri.
- Ürün fotoğrafları için depolama çözümü; sağlayıcı ve maliyet koşulları ayrıca değerlendirilecek.
- Harita ve hava durumu için iki farklı web servisi; sağlayıcılar henüz seçilmedi.

## Geliştirme sırası

1. Android araçlarının kurulumu ve çalışan başlangıç projesi.
2. Örnek verilerle ürün listesi, ürün detayı ve kamp alanları ekranları.
3. Kayıt, giriş, profil ve rol yönetimi.
4. Firebase veri bağlantıları ve erişim kuralları.
5. Sepet, stok kontrolü ve sipariş oluşturma.
6. Admin işlemleri.
7. Harita ve hava tahmini entegrasyonları.
8. Test, veritabanı dışa aktarımı, rapor ve sunum hazırlığı.

Her adımda kullanılan kodun amacı açıklanacak ve çalışan davranış kontrol edilecek.

Detaylar: [Proje planı](docs/proje-plani.md).

## Hesap işlemlerini deneme

Firebase Console Authentication bölümünde Email/Password sağlayıcısını etkinleştirin. Profil > Hesap oluştur yolundan kayıt olun. Hesap Authentication > Users listesinde görünmelidir. Çıkış, yeniden giriş, oturumun yeniden açılışta korunması, ad soyad güncelleme ve sıfırlama e-postasını kontrol edin. Tekrar kayıt ve hatalı şifreyle giriş hata mesajı göstermelidir. Şifreler uygulama tarafından yerel diske veya Firestore veritabanına kaydedilmez.

Oturum açılmadan mağaza, kamp alanları, sepet ve profil gezinmesi gösterilmez. Giriş ekranında kayıt ve şifre sıfırlama kullanılabilir. Çıkış yapınca giriş ekranına dönülür. Bu ekran kontrolü, ileride eklenecek Firestore sunucu erişim kurallarının yerine geçmez.

Firestore kurulum adımları: [Firebase kurulumu](firebase/README.md). Mağaza artık Firestore products koleksiyonunu okur; gizli bir örnek veri geri dönüşü yapılmaz. Sepet ve favoriler hesap başına saklanır. Önceki cihaz genelindeki demo sepeti yeni hesaplara aktarılmaz.

## Admin ürün yönetimi

Admin hesabıyla giriş yaptıktan sonra Profil > Admin · Ürün yönetimi bölümünü açın. Yeni ürün ekleyebilir, ürünün adını, kategorisini, açıklamasını, fiyatını ve stok miktarını düzenleyebilirsiniz. Satışı kapatılan ürün kullanıcı mağazasında görünmez. Silme işlemi onay penceresi gerektirir. Firestore kuralları ürün yazma işlemlerini admin yetkisiyle sınırlar. Fiyat kuruş olarak saklanır; 1299,90 veya 1299.90 biçiminde girilebilir.

Son doğrulama: APK derlemesi ve 12 birim testi başarılı. Telefon kurulumu başarılı; admin ekranındaki bulut yazma işlemleri kullanıcı tarafından ayrıca denenmelidir.

## E-posta akışları

Kayıt sonrasında Firebase Authentication Türkçe doğrulama e-postası gönderir. E-postası doğrulanmamış hesaplarda mağaza yerine doğrulama ekranı açılır. Tekrar gönderme, doğrulama durumunu sunucudan kontrol etme ve başka hesapla giriş işlemleri bulunur. Kontrol başarılıysa kimlik belirteci yenilenir. Mevcut hesaplar da doğrulama adımını tamamlamalıdır. Şifremi unuttum ekranı gerçek Firebase şifre sıfırlama e-postası gönderir. E-posta teslimi gelen kutusu üzerinden ayrıca doğrulanmalıdır. Firestore kurallarına email_verified şartı henüz eklenmedi; doğrulama kapısı bu aşamada uygulama arayüzündedir.

Sipariş e-postası görsel taslağı: docs/siparis-epostasi-taslak.html. Örnek veriler içerir; otomatik gönderim ve Siparişlerim ekranı henüz bağlı değildir. Kullanıcı tercihi tamamen ücretsiz ilerlemektir; Blaze veya ücretli e-posta planı etkinleştirilmedi.

## Siparişler ve arayüz güncellemesi

Sepet > Siparişi tamamla ile ürün çeşidi sınırı olmayan sipariş oluşturulur. Sipariş başarıyla sunucuya kaydedilince sepet temizlenir ve Siparişlerim açılır. Profil > Siparişlerim kullanıcının kendi siparişlerini gösterir. Admin > Sipariş yönetimi tüm siparişleri onaylama veya reddetme olanağı verir. Onay bir Firestore transaction içinde güncel fiyat ve stok kontrolünden sonra stok düşürür. Bekleyen siparişler stok rezervasyonu yapmaz. Fiyat değişmişse eski fiyatla onay yapılmaz; sipariş reddedilip güncel fiyatla yeniden oluşturulabilir. Ödeme ve kargo işlemleri henüz bulunmaz.

Sipariş kuralları Firebase panelinde yayımlandı. Oluşturma doğrulanmış hesapla sınırlıdır; bekleyen siparişlerin sahipliği ve durumu sunucu kurallarıyla korunur. Satırların tümü, toplam, tekrar eden ürün, güncel fiyat ve stok yetkili admin onay transaction işleminde kontrol edilir; bekleyen sipariş tutarı henüz onaylanmış sayılmaz. Sipariş durumu sadece admin tarafından pending durumundan approved/rejected durumuna taşınabilir. Sipariş silme kapalıdır.

Arayüzde sepete ekleme bildirimi, animasyonlu adet değişimi, kart boyutu geçişleri, ürün detayı renk geçişi ve sipariş durum etiketleri bulunur. 17 birim testi ve APK derlemesi başarılıdır. Emülatör kurulumu ve açılışı kontrol edildi; gerçek hesapla sipariş oluşturma/onaylama ve kullanıcılar arası erişim henüz uçtan uca test edilmedi.

Stok senkronizasyonu: sepete ekleme stok düşürmez. Onay bekleyen siparişler rezervasyon yapmaz. Admin onayında sipariş durumu ve tüm ürün stokları tek Firestore transaction ile kaydedilir. Aynı sipariş tekrar onaylanamaz; eşzamanlı stok değişikliği transaction yeniden denemesinde kontrol edilir. Ürün listener mağazayı ve mevcut sepet adet sınırlarını günceller. Reddedilen veya başarısız sipariş stok düşürmez. Uygulamadaki ürün çeşidi sınırı kaldırıldı; Firestore belge/transaction altyapı sınırları geçerlidir. Son doğrulama: 22 birim testi ve APK derlemesi. Gerçek bulut sipariş-onay testi kullanıcıyla yapılmalıdır.

## Saat ve mağaza düzeni

Siparişler Firestore sunucu zamanıyla kaydedilir ve cihaz saat diliminden bağımsız olarak Europe/Istanbul saat diliminde gösterilir. Saat dilimi ve gün değişimi için iki test eklendi. Mağaza ürünleri iki sütunlu kartlar halinde gösterilir. Geri dönüş düğmeleri tam genişlikte ve en az 52 dp yüksekliktedir. Üst Pusula başlığı mağazanın ana görünümüne döner ve ürün arama/kategori filtrelerini sıfırlar. Adminin kendi siparişini onaylaması kullanıcının isteğiyle şimdilik test için açık kalmıştır. Son kontrol: APK derlemesi ve 24 birim testi başarılı.

Profil ekranı hesap özeti, kamp hazırlığı (siparişler/favoriler), görünüm ve açılır yönetici araçlarına ayrıldı. Ad düzenleme, şifre sıfırlama ve çıkış Hesap ayarları penceresine taşındı. Şifre sıfırlama e-postası ve çıkış ayrı onay gerektirir; Vazgeç veya geri hareketi işlem yapmadan döner. Örnek ürün ekleme de açıklamalı onay gerektirir. APK derlemesi ve mevcut 24 test başarılı; onay pencerelerinin emülatörde kullanıcı tarafından denenmesi gerekir.
