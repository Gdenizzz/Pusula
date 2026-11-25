# Firestore dışa aktarımı ve geri yükleme

`firestore.json`, gerçek Pusula veritabanından alınmış **tür bilgili JSON dışa aktarımıdır**. SQL değildir. Firebase'in ücretli, Cloud Storage tabanlı yönetilen export diziniyle aynı format olduğu iddia edilmez. Eşlik eden `server/scripts/restore-data.js` ile geri yüklenir; geri yükleme yerel Firestore emülatöründe bütün belgeler ve alan türleri karşılaştırılarak test edilir.

Paylaşılan kopyada hesap UID'leri, adlar ve e-postalar anonimleştirilmiştir. Ürünler, sipariş kalemleri, tutarlar, stoklar, durumlar, zaman damgaları ve belgeler arasındaki kullanıcı eşleşmeleri korunur. `authentication-demo.json` yalnızca örnek hesap metadatasıdır; parola, parola özeti, salt, token veya hizmet hesabı anahtarı içermez. Örnek e-postalar `example.invalid` alanındadır ve hesaplar devre dışıdır.

## Tam özel yedek

Orijinal Firestore dışa aktarımı ve sınırlı Authentication metadatası, proje sahibinin bilgisayarında Git dışında `server/.local/backups/TARIH/` altında saklanır. Authentication parola özetleri bu özel kopyada da dışa aktarılmaz; orijinal hesap parolaları bu dosyalardan geri getirilemez. Mobil uygulamanın Firebase kullanıcılarına e-posta doğrulama / parola sıfırlama akışları ayrıca mevcuttur.

## Ücretsiz yerel geri yükleme

Sunucu bağımlılıkları için `server` klasöründe `npm ci` çalıştırın. Java ve Node.js kurulu olmalıdır. Bir terminalde, proje kökünden:

```powershell
server/node_modules/.bin/firebase emulators:start --only firestore --project demo-pusula
```

İkinci terminalde, proje kökünden:

```powershell
$env:FIRESTORE_EMULATOR_HOST='127.0.0.1:8789'
$env:GCLOUD_PROJECT='demo-pusula-restore'
node server/scripts/restore-data.js firebase/export/firestore.json
```

Bu komut hesap oluşturmaz ve gerçek Firebase'e yazmaz. Belgeleri verilen yollarına `set` ile yükler; yedekte bulunmayan mevcut belgeleri silmez. Tercihen boş bir test veritabanında çalıştırın. Zaman damgasının saniye/nanosaniye değeri, map, dizi, null, boolean, sayı, bytes, geopoint ve belge referansları korunur.

Gerçek başka bir Firebase projesine yazma, hizmet hesabı ve açık proje doğrulaması gerektirir. Betik bunu varsayılan olarak engeller. Canlı Pusula veritabanına geri yükleme yapılmamıştır.

İçeriği değiştirip yerel doğrulamayı tekrar çalıştırmak için `server` klasöründe `npm run test:rules` kullanın. Bu komut güvenlik kurallarını ve dışa aktarımın geri yüklenmesini izole `demo-*` projelerinde sınar.

## Güncel teslim yedeği

25 Kasım 2026: 21 ürün, 5 sipariş, 5 profil, 2 rol ve 1 denetim kaydı olmak üzere 34 Firestore belgesi; 7 hesabın anonim örnek metadatası. Güncel JSON izole emülatöre geri yüklenmiş ve bütün alan/türler karşılaştırılmıştır. Bu, dışa aktarım anının kopyasıdır; daha sonraki telefon testlerinde oluşan kayıtları kendiliğinden içermez.
