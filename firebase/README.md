# Firestore başlangıç kurulumu

1. Firebase panelinde Build > Firestore Database > Create database yolunu açın. Standard edition ve production mode seçin. Konum seçimini kaydetmeden önce kontrol edin; mevcut veritabanının konumu sonradan değiştirilemez.
2. Rules sekmesine firestore.rules dosyasının tamamını kopyalayıp Publish ile yayımlayın. Test mode kullanılmaz.
3. Authentication > Users bölümünde admin olacak kendi hesabınızın UID değerini kopyalayın.
4. Firestore Data sekmesinde admins koleksiyonunu oluşturun. Belge ID olarak UID değerini girin. enabled alanını boolean true olarak kaydedin. Bu yetki yalnızca Firebase panelinden atanır; kullanıcı uygulamadan kendisini admin yapamaz.
5. Pusula'da Profil bölümüne girin. Admin başlangıç verileri kartındaki Örnek ürünleri ekle düğmesine basın. Eksik olan 10 örnek ürün products koleksiyonuna atomik işlemle eklenir; mevcut kayıtlar değişmez.
6. Mağazaya dönün. Firestore'daki bir ürünün fiyatını veya stok bilgisini panelden değiştirerek ekranın yenilendiğini kontrol edin. isOnSale false olduğunda ürün listeden kalkmalıdır.

Bu aşamada yalnızca ürün okumaları ve admin örnek veri yazımı hazırdır. Siparişler, kullanıcı profilleri ve hesap pasifleştirme için ayrıca sunucu kuralları hazırlanacaktır. Bu dosya, Firebase'in resmî veritabanı yedeği değildir.
