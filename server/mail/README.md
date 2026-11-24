# Hesap e-postaları

Doğrulama, şifre sıfırlama ve e-posta değişikliği için Pusula simgeli Türkçe HTML tasarımları bu klasördedir. %LINK% ve %EMAIL% Firebase yer tutucularıdır; gerçek eylem kodu tasarım dosyasına yazılmaz.

24 Kasım 2026 gerçek proje geri okuması: notification.defaultLocale=tr, gönderen adı Pusula, reply-to carsieticaret@gmail.com ve gönderim yöntemi DEFAULT. Konu satırları Firebase yönetimindeki Türkçe metinlerdir. Konu alanını özelleştirme ve sıfırlama gövdesi API’den EMAIL_TEMPLATE_UPDATE_NOT_ALLOWED ile reddedildi. Diğer gövde istekleri HTTP’de kabul edilmiş görünse de geri okumada logo bulunmadı; dolayısıyla hiçbir özel HTML gövdesi etkin diye işaretlenmedi.

Mevcut ücretsiz Firebase teslimatı korunur. Bu HTML dosyaları hazırlanmış tasarımlardır; gerçek gelen kutusunda logolu e-posta gönderildiği iddiası değildir. Tam HTML logo tasarımı için Firebase’in desteklediği ayrı bir posta gönderim yapılandırması gerekir; bu projede yeni sağlayıcı, SMTP parolası, ücret veya hesap eklenmedi.

Yalnızca yerel yetkili yönetici, mevcut GOOGLE_APPLICATION_CREDENTIALS ortam ayarıyla node server/scripts/configure-auth-emails.js komutundan geri okumayı görebilir. --apply desteklenen alanları uygular, önce server/.local/mail altında özel yedek alır; otomatik başlangıçta çalışmaz ve e-posta göndermez. SMTP, alan adı ve doğrulama/şifre sıfırlama eylem URL’leri değiştirilmez. Her zaman son geri okumayı esas alın.
