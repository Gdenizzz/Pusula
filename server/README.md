# Pusula hesap yönetimi servisi

Admin aynı uygulamaya kendi hesabıyla girer ve rolü doğrulandıktan sonra doğrudan **Yönetim paneli** açılır. Ürünler, kullanıcılar, siparişler ve hesap işlemi geçmişi buradadır. Normal kullanıcılar yönetim panelini göremez. Yetki, sunucuda `admins/{uid}.enabled = true` belgesinden doğrulanır.

Bu servis Firebase Authentication Admin SDK ile gerçek kullanıcı hesaplarını yönetir. Ücretli bir bulut planı açmaz; bilgisayarda çalışır ve mevcut Firebase projesinin kotalarını kullanır. Sunucu kapalıysa kullanıcı yönetimi, işlem geçmişi ve kendi hesabını pasifleştirme çalışmaz. Güncel Firestore kuralları yayımlandıktan sonra normal giriş, ürün ve sipariş işlemleri bu servis olmadan da çalışır.

Render Free kurulum adımları: [RENDER.md](RENDER.md). Bulut kurulumu tamamlanana kadar aşağıdaki yerel servis kullanılır.

## İlk kurulum

1. Firebase Console → Pusula → Proje ayarları → Hizmet hesapları → Firebase Admin SDK → Yeni özel anahtar oluştur.
2. Anahtarı bilgisayarında güvenli bir konumda tut. İçeriğini sohbete, Git'e veya Android kaynaklarına kopyalama. `google-services.json` farklıdır; admin yetkisi sağlamaz.
3. Node.js 22 veya üstü ile PowerShell'den çalıştır:

```powershell
cd C:\Users\agize\source\repos\Pusula\server
.\Start-Server.ps1 -ServiceAccountPath 'C:\anahtarin-yeri\pusula-key.json' -PublishRules
```

`-PublishRules` önce aktif kuralları `.local` içine yedekler, sonra `../firebase/firestore.rules` dosyasını yayımlar. Hizmet hesabının bu yetkisi yoksa dosyanın tamamını Firebase Console → Firestore → Rules bölümünden yayımla. **Yeni uygulamadan önce kurallar yayımlanmalıdır**; eski kurallar hesap durumu okumalarını reddeder ve uygulama güvenli biçimde erişimi durdurur.

Sonraki başlatmalarda `Start-Server.ps1` yeterlidir. Anahtar kopyalanmaz; yalnızca dosya yolu Git dışında tutulan `.local/config.json` içinde hatırlanır. Sunucu `127.0.0.1:8787` adresinde arka planda çalışır, yerel ağa açılmaz. Başlatma logları `.local` içindedir. `GET /health` yanıtı `{"ok":true}` olmalıdır.

## Android bağlantısı

- Debug sürüm Android emülatöründen `http://10.0.2.2:8787` adresini kullanır. HTTP istisnası yalnızca debug kaynaklarında yerel adreslere tanımlıdır.
- Mevcut yerel bağlantı emülatör içindir; USB telefonda emülatör adresi kullanılamaz.
- Bilgisayardan bağımsız kullanım için servis güvenilir bir sunucuda HTTPS arkasına taşınabilir. Gradle kullanıcı ayarına `PUSULA_ACCOUNT_API_URL=https://sunucu-adresin` eklenir. Release sürüm yerel HTTP varsayılanını içermez.
- Gizli anahtarlar APK, BuildConfig, gradle.properties ve Git'e eklenmez.

## Hesap işlemleri

- Kullanıcılar Authentication'dan 40'arlı sayfalarla alınır; eski hesaplar da görünür. Arama ve filtreler yüklenen kayıtlarda çalışır; devam sayfası ayrıca yüklenir. Şifre, parola özeti ve özel claim alanları listede gönderilmez.
- Profil düzenleme ad-soyad ve e-postayı kapsar. E-posta değişince doğrulama kaldırılır ve oturumlar iptal edilir; kullanıcı yeni adresini doğrular.
- Dondurmada Auth hesabı devre dışı bırakılır, yenileme tokenları iptal edilir. Firestore profil durumu eski ID tokenlarıyla korunan verilere erişimi de engeller.
- Silmede Auth hesabı kaldırılır; eski tokenları engelleyen asgari bir `deleted` kaydı tutulur. Siparişler ve siparişteki müşteri adı korunur; bu işlem geçmiş verilerin tamamen anonimleştirilmesi anlamına gelmez.
- Kendi hesabını veya başka adminleri kullanıcı listesinden değiştirme, silme ve dondurma engellenir. Normal kullanıcı kendi hesabını mevcut şifresini doğrulayarak pasifleştirir; yeniden açmayı admin yapar. Admin kendini pasifleştiremez.
- Her yönetici değişikliğinde şifre yeniden doğrulanır. Sunucu, son 10 dakika içinde doğrulanmış oturum ister. Şifre Node servisine gönderilmez; doğrudan Firebase Authentication ile doğrulanır.
- Hesap yönetimi işlemleri `adminAudit` içinde başlatıldı/tamamlandı/başarısız durumuyla tutulur. Ürün ve sipariş geçmişi bu listeye dahil değildir.
- Aynı hesap üzerindeki eşzamanlı işlemler tek sunucu sürecinde kilitlenir. Çoklu sunucuya geçilirse dağıtık kilit gerekir.
- Auth ve Firestore arasında ortak transaction yoktur. Hata durumları korumacı sırayla ele alınır; Auth güncellemesi tamamlanıp eşitleme başarısız olursa ayrı mesaj gösterilir. Liste yenilenip sonuç kontrol edilmelidir. Silme/dondurma Auth tarafında başarısız olursa önceki profil geri yüklenir.

## Testler

```powershell
npm ci
npm test
$env:JAVA_HOME='C:\Program Files\Java\jdk-23'
npm run test:rules
```

Kuralların testleri yalnızca `demo-pusula` projesindeki yerel Firestore emülatöründe çalışır. Canlı hesap silinmez, dondurulmaz ve e-posta gönderilmez.

Resmî kaynaklar: [Admin kullanıcı yönetimi](https://firebase.google.com/docs/auth/admin/manage-users), [oturum iptali](https://firebase.google.com/docs/auth/admin/manage-sessions), [sunucu kurulumu](https://firebase.google.com/docs/admin/setup), [Android hesap yönetimi](https://firebase.google.com/docs/auth/android/manage-users).


## Canlı bağlantı doğrulaması (12 Kasım 2026)

Hizmet hesabı yerel dosya yoluyla yapılandırıldı. Önceki kurallar server/.local içinde yedeklendi; yeni kurallar yayımlandı ve canlı kuralların kaynak dosyayla eşleştiği doğrulandı. Health yanıtı başarılı; kimliksiz kullanıcı ve işlem geçmişi istekleri 401 ile reddedildi. Canlı projede 3 Authentication hesabı, 1 etkin admin ve 21 ürün okundu. Gerçek kullanıcılar silinmedi/dondurulmadı. Bağlı emülatör olmadığı için APK bu aşamada cihaza yüklenmedi; uygulama içi canlı admin testi ayrıca yapılmalı. Bilgisayar yeniden açıldığında Start-Server.ps1 ile servis yeniden başlatılmalıdır.


Yönetici/müşteri arayüzleri ayrıdır. Admin hesabı alışveriş siparişi oluşturamaz; bu kısıt yalnızca arayüzde değil Firestore kurallarında da uygulanır. Normal kullanıcıların Favoriler sekmesi yönetim menüsünde gösterilmez.


## Kamp verisi aynı serviste

`GET /v1/camps` kamp verisini aynı Render servisi üzerinden sunar. İlave hesap, API anahtarı, ortam değişkeni veya ikinci Render servisi gerekmez. OpenStreetMap/Overpass tek kamp kaynağıdır. Güncel sorgu başarısızsa aynı kaynaktan 12 Kasım 2026 tarihinde alınan başlangıç önbelleği veya süreçteki son başarılı veri korunur; `pusula.fetchedAt`, `pusula.stale` ve `pusula.refreshing` durumu yanıtta bulunur. `/health` ve yönetici yetkilendirmesi değişmez. Otomatik dağıtım açıksa bu değişikliklerin main dalına gönderilmesi yeterlidir. Android'e yeni APK yüklenmelidir.
