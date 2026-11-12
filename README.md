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

Ürün fotoğrafları: admin ürün formundaki isteğe bağlı HTTPS bağlantısı imageUrls alanına kaydedilir. Önizleme, mağaza kartı ve detay ekranı aynı fotoğrafı gösterir. Boş bağlantı fotoğrafı kaldırır. Telefon galerisinden yükleme henüz yoktur. İndirme arka planda, süre ve boyut sınırıyla yapılır; çözümlenen görseller 1024 piksele küçültülür ve bellek önbelleğine alınır. Bağlantı doğrudan resim yanıtı vermelidir; yönlendirme yapan sayfa bağlantıları desteklenmez. APK derlemesi ve 27 birim testi başarılı. Gerçek bağlantıyla Firestore kaydı ve ekranda gösterim kullanıcı tarafından ayrıca denenmelidir.


## Kamp önerileri ve harita

Katalog 20 örnek ürüne genişletildi. Admin hesabı ilk açıldığında yalnızca 10 yeni ürün kimliği Firestore transaction ile eklenir; mevcut ürünlerin fiyat ve stok düzenlemeleri korunur.

Kamp alanlarının tek kaynağı canlı Overpass API / OpenStreetMap’tir. Harita, liste, admin ve favori detayları aynı veri akışını kullanır. Elle hazırlanmış turizm önerileri kaldırıldı.

Detay ekranındaki Haritayı göster düğmesi OpenStreetMap yer aramasını uygulama içindeki WebView üzerinden açar; Google Haritalar bağlantısı da bulunur. Sonuç kesin koordinat garantisi vermez; doğru tesis kontrol edilmelidir. Bu özellik harita web sayfası kullanır, ödevdeki ikinci web API gereksiniminin tamamlandığı anlamına gelmez. Hava durumu bağlantısı henüz tamamlanmadı.

Doğrulama: assembleDebug ve 27 birim testi başarılı. Haritanın etkileşimli görünümü kullanıcı tarafından emülatörde ayrıca denenmelidir.


Türkiye haritası: Keşfet ekranına Leaflet/OpenStreetMap işaretli harita eklendi. Kamp ve karavan kayıtları Türkiye sınır alanı sorgusuyla Private.coffee Overpass üzerinden alınır, 7 gün WebView yerel önbelleğinde tutulur. Yükleme hatası yeniden deneme düğmesi gösterir. 12 öneri seçkisi ayrı korunur. Harita kayıtları tüm gerçek kamp alanlarının eksiksiz listesi veya güncel kamp izni garantisi değildir. Kaynak: https://wiki.openstreetmap.org/wiki/Overpass_API, lisans ODbL / © OpenStreetMap contributors. Konum desteği harici harita servisine yaklaşık bölge aktarımı için kullanıcının açık onayı beklenirken eklenmedi. Bu geliştirme ortamındaki veri sorguları zaman aşımına uğradı; gerçek veri yükleme ve harita görünümü henüz doğrulanamadı.


Kamp verisi: https://maps.mail.ru/osm/tools/overpass/api/interpreter (Overpass, VK Maps). Türkiye alanındaki isimli tourism=camp_site ve caravan_site kayıtları tek sorguda alınır. İl sınırları kamp kaynağı değildir; mevcut geoBoundaries / OSM 2021 geometrisi il eşleştirme ve görsel sınır katmanı için korunur (CC BY-SA 2.0).


İsim, koordinat ve turizm türü doğrulanır; isimsiz, kullanım dışı, özel/kapalı erişimli ve il poligonuna eşleşmeyen kayıtlar elenir. İl başına adres, iletişim ve olanak doluluğu en yüksek en fazla 5 alan seçilir. Eşit puanlar sabit OSM kimliğiyle sıralanır; bu kalite/ziyaretçi puanı değildir. Sayılar API güncellemelerine göre değişir.


Deniz/Göl/Orman/Doğa/Tesis ve arama/favori filtreleri korunur; ortam kategorileri yalnızca OSM etiketinde açıkça varsa atanır. İlk işaret tıklaması küçük kutuyu, ikinci tıklama detayları açar; yol tarifi koordinata gider. Kamp görselleri yalnızca aynı OSM kaydındaki güvenli image bağlantısından gelir. Eski Commons fotoğraf listesi kaldırıldı; eksik görsel/olanaklar açıkça belirtilir.


Harita işaretinin üzerine fareyle gelince ad, il ve kayıtta bulunan tesis bilgileri tooltip olarak gösterilir; tıklama detay sayfasını açmaya devam eder. Favoriler Firebase UID başına farklı SharedPreferences anahtarında tutulur; hesap değişince state ilgili hesaptan yeniden yüklenir. Yerel saklama vardır, cihazlar arası bulut eşitlemesi yoktur. Harita favorileri de Favorilerim listesine dahil edildi; yeni favoriler aynı adlı farklı yerleri ayırmak için kamp kimliğiyle saklanır. Eski ad temelli kayıtlar okunmaya devam eder. Favorilerim kısayolu arama ve kategori filtrelerini sıfırlar. Fotoğraf kapsamı hâlâ iki doğrulanmış Karagöl görselidir; tüm kamp alanları için fotoğraf mevcut değildir.


Kamp işaretine ilk tıklama kısa bilgi kutusunu açar. Açık kutunun işaretine ikinci tıklama veya Detayları gör düğmesi uygulamadaki detay sayfasını açar. Kutuda Yol tarifi düğmesi bulunur; detay ekranında da Google Haritalar yol tarifi bağlantısı vardır. Harita kayıtları kendi koordinatlarına, koordinatsız öneriler yer adı/şehir sorgusuna yönlendirilir. Başlangıç konumu Pusula tarafından okunmaz veya bağlantıya eklenmez; Google Haritalar'da kullanıcı başlangıç noktasını seçebilir. Google Maps uygulaması yoksa HTTPS bağlantısı tarayıcıda açılır. Koordinat hedefi, Türkçe sorgu kodlama ve geçersiz koordinat geri dönüşü için 3 test eklendi; toplam 30 birim testi başarılı. Ayrı tarayıcı testinde ilk/ikinci tıklama, yol tarifi hedef kimliği ve detay düğmesi doğrulandı.


Compose Preview: Android Studio’da app/src/main/java/com/pusula/app/PusulaPreviews.kt dosyasını açıp Split veya Design seçin. Mağaza (açık/koyu/küçük telefon), ürün detayı, giriş, kayıt ve şifre sıfırlama önizlemeleri gerçek ortak UI bileşenlerini örnek verilerle kullanır. Firebase, hesap işlemleri ve uzak fotoğraf indirme başlatılmaz. Harita ve gerçek hesap/sipariş işlemleri emülatörde Run ile denenir.


Görsel tasarım: orman yeşili/krem palet, açık ve koyu tema, topoğrafik arka plan çizgileri, Canvas ile dağ/çadır/güneş çizimi ve yavaş bulut animasyonu eklendi. Dekoratif öğeler dokunmaları engellemez; Preview sabit gösterilir. Kartlar metin boyutuna göre uzar; alt menü ve marka simgeleri vektör olarak çizilir.


Şifre sıfırlama ekranındaki dekoratif giriş kutusu kaldırıldı (uygulama ve Preview). Mevcut 20 ürüne özel orijinal yerel vektör çizimler drawable/product_*.xml dosyalarına eklendi. Bunlar marka/model fotoğrafı değil, temsili çizimlerdir. Yüklenen fotoğraf varsa önceliklidir; çizimler internetsiz, fotoğrafsız durumda ve Preview’da kullanılır. Yönetici ürün düzenleme ekranında da yerel görsel görünür. PusulaPreviews.kt içinde ürün görselleri önizlemesi eklendi.


## Yönetim paneli ve hesap yönetimi

Profilde yetkili hesap için Yönetim paneli düğmesi bulunur. Ürün ve sipariş yönetimi yanında kullanıcı listeleme/arama/filtre, ad-soyad ve e-posta düzenleme, dondurma/yeniden açma, kalıcı silme ve hesap işlem geçmişi eklenmiştir. Hesap ayarlarında yeni e-postayı doğrulayarak adres değiştirme ve kullanıcının kendini pasifleştirmesi vardır. Ayrıcalıklı işlemler bilgisayarda çalışan Node/Firebase Admin SDK servisi gerektirir; ücretli bulut planı açılmaz. Canlıya geçiş için hizmet hesabı yapılandırması ve güncel Firestore kurallarının yayımlanması gereklidir. Kurulum: [server/README.md](server/README.md). Veri modeli ve hesap yönetimi akışı: [docs/veri-modeli.md](docs/veri-modeli.md). Önceki tarihsel geliştirme notlarındaki eksik hesap yönetimi ifadeleri bu kod değişikliğiyle güncellenmiştir; canlı Firebase kurulumu ayrıca doğrulanmalıdır.


Oturum açılışı: yeni uygulama başlatmasında önceki Firebase oturumu kapatılır ve kullanıcının yeniden giriş yapması istenir. Aynı süreçteki ekran döndürme/yapılandırma değişikliği oturumu kapatmaz. Admin için normal kullanıcıdan ayrı bir Authentication hesabı ve admins belgesi kullanılır. E-posta doğrulanmadan admin servislerine erişilemez.


## Rol ayrımı, favoriler ve harita yanıt süresi (12 Kasım 2026)

Yönetici hesabı, rolü sunucudan doğrulandıktan sonra doğrudan yönetim çalışma alanına gider. Mağaza/keşfet/favori/sepet menüleri yöneticiden ayrıldı; adminin müşteri siparişi oluşturması Firestore kuralında da engellendi. Normal kullanıcının alt menüsü Mağaza, Keşfet, Favoriler, Sepet ve Profil’dir. Favoriler hem harita kayıtlarını hem seçkiyi kapsar; UID bazlı yerel saklama korunur.

ANR kaydında ana iş parçacığının WebView.loadDataWithBaseURL içinde büyük HTML metnini dönüştürürken takıldığı görüldü. HTML artık 612 baytlık bir giriş dosyasıdır. Leaflet, stil, JavaScript ve JSON dosyaları WebViewAssetLoader ile appassets.androidplatform.net adresinden ayrı okunur. Kamp listesi arka planda bir kez yüklenir ve önbelleğe alınır. Sürekli dekoratif animasyon kısa bir giriş animasyonuna dönüştürüldü.

Doğrulama: Android derlemesi ve 30 birim testi; yerel Firestore emülatöründe 10 yetki testi; Android emülatöründe 2 cihaz testi başarılı. Cihaz testi 236 kamp/81 il yükledi; soğuk WebView başlatması dahil en uzun ana iş parçacığı gecikmesi 1882 ms olarak ölçüldü. Farklı iki UID’nin favorileri kayıt/yeniden okuma ve silme işlemlerinde ayrı kaldı. Testler ekran görüntüsü veya kullanıcı arayüzüne dokunma olmadan çalıştı; tüm cihazlarda ANR olmayacağı garantisi değildir.


## Sipariş belgesi ve admin kamp görüntüleme

PUS sipariş numarası korunur. Kullanıcı kendi siparişini, admin görüntülediği siparişleri Android’in dosya kaydetme seçicisiyle PDF olarak dışa aktarabilir. Belge alıcı, tarih, durum, ürün, adet, birim fiyat ve toplam tutarı gösterir. Bu bir sipariş özetidir; gerçek faturalandırma/ödeme entegrasyonu yoktur ve vergi bilgisi uydurulmaz. PDF üretimi IO iş parçacığındadır; hesap değiştiğinde veya sipariş tutarı kalemlerle uyuşmadığında dışa aktarma reddedilir. Tutarların gösteriminde BigDecimal kullanılarak kuruş hassasiyeti korunur.

Yönetim paneli → Özet → Kamp alanları bölümü de aynı Overpass verisini kullanır. Kamp kaydı CRUD veya ayrı admin kamp kataloğu yoktur; müşteri favorileri ve alışveriş admine açılmaz.

Doğrulama: derleme ve 31 birim testi başarılı. Android PDF motorunda iki cihaz testi geçti: 60 ürünlü 5 sayfalı belge ve tutarsız toplamı reddetme. Örnek PDF’nin tüm sayfaları render edilip incelendi; 60 satırın tamamı, Türkçe karakterler, kesin toplam ve sayfa kenarları kontrol edildi.

## Tek kaynaklı canlı kamp akışı (12 Kasım 2026)

Android kamp verisini hesap yönetimi için zaten kullanılan Render servisinin `/v1/camps` adresinden alır. Veriler IO iş parçacığında doğrulanır ve uygulamanın özel alanına atomik yazılır. Önbellek 24 saat geçerlidir; kullanıcı elle yenileyebilir (istekler arasında en az 60 saniye). Başarısız/kısmi/boş yanıt geçerli önbelleği ezmez. İlk kullanım internet ister; sonraki ağ hatalarında aynı API’nin son kayıtları ve alınma zamanı gösterilir. OSM kimlikli kullanıcı favorileri korunur; ilk 5 dışına çıkan alanların detayları tam isimli API listesinde bulunabilir. Artık bulunamayan eski favoriler sessizce silinmez.

Harita JSON verisi WebViewAssetLoader üzerinden küçük ayrı bir akış olarak sunulur; ana iş parçacığına büyük HTML/JSON enjekte edilmez. Sabit kamp JSON dosyaları APK’dan çıkarıldı. Harita zemini için internet gerekir. Tesisin açık, müsait veya kamp izninin güncel olduğu garanti edilmez. Kamu API’sinin kesintisiz çalışma garantisi yoktur. İkinci farklı API sonraki kapsamda değerlendirilecek. Yeni sunucu, sağlayıcı hesabı veya API anahtarı eklenmez.

### Ödev için tek mevcut sunucu

Kamp ve hesap işlemleri aynı Render Node sürecinde çalışır. `/v1/camps` herkese açık OSM kamp verisidir; yönetici uç noktalarının yetki kontrolleri değişmez. Sabit uç nokta ve sabit Türkiye sorgusu kullanılır; istemci başka adres/sorgu veremez. Sunucu tüm cihazlar için tek bir isteği paylaşır, arka planda yeniler ve başarısız/kısmi yanıtla geçerli veriyi değiştirmez. Ortak yenileme en az 10 dakika aralıklıdır; veri yaşı 6 saati aşınca sonraki okumada yenileme denenir. Ağ isteği 20 saniyeyle sınırlıdır ve kamp ekranını bekletmez.

`server/data/camps-cache.json`, 12 Kasım 2026 tarihinde aynı Overpass API'den başarıyla alınan 740 isimli kaydın başlangıç önbelleğidir; ayrı bir kamp kaynağı veya elle hazırlanmış liste değildir. Alınma zamanı ve OSM veri zamanı korunur. Render yeniden başladığında bu güvenli başlangıç verisi hazırdır; yenileme başarılıysa bellekteki yeni veri kullanılır. Sonradan alınan bellekteki veri yeniden başlatmada kaybolabilir; bu bir üretim ortamı veri arşivi değildir. Eski veride uygulama bunu açıkça belirtir. Harita zemini çevrimdışıyken gösterilmeyebilir; kamp listesi ve detayları son kayıttan kullanılabilir.

Doğrulama: 24 sunucu testi; 37 Android birim testi. Cihaz testleri isim/il seçimi, önbellek, 405 işaretli harita ve kullanıcıya özel favorileri kapsar. Yayındaki `/v1/camps` için ayrı isteğe bağlı cihaz testi vardır; testin başarılı olması harici Overpass yenilemesinin o anda başarılı olduğu anlamına gelmez, ortak önbellek de geçerli yanıttır.


## Yönetici sipariş bildirimleri

Yönetim panelinin sağ üstündeki zil, mevcut Firestore sipariş dinleyicisinden türetilen bildirimleri açar. Okunmamış sipariş sayısı rozetle gösterilir. Bir bildirim seçildiğinde tam sipariş kimliğiyle yalnızca ilgili siparişin güncel detayı açılır; mevcut onay/ret ve PDF işlemleri burada kullanılabilir. Geri oku bildirim listesine döner. Bulunamayan sipariş başka siparişlere yönlendirilmez. Normal kullanıcının sipariş kapsamı korunur.

Okundu kimlikleri cihazda yönetici UID'sine özel saklanır ve yeniden girişte korunur; ilk kullanımda geçmiş siparişler de okunmamış görünebilir. Bu özellik uygulama içidir; yeni sunucu, koleksiyon, e-posta/SMS hizmeti veya arka plan push kurulumu gerektirmez. Studio için gerçek bileşeni kullanan Bildirimler önizlemesi de eklenmiştir.
