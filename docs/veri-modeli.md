# Pusula veri modeli ve hesap yönetimi akışı

Bu diyagram NoSQL belgeleri arasındaki mantıksal ilişkileri gösterir; Firebase Authentication hesapları Firestore koleksiyonu değildir. Firestore otomatik yabancı anahtar denetimi yapmaz. `Order.items` gömülü satırlardır ve sipariş anındaki ürün adı/fiyatını saklar.

```mermaid
erDiagram
    AUTH_ACCOUNT ||--o| USER_PROFILE : "uid"
    AUTH_ACCOUNT ||--o| ADMIN_ROLE : "uid"
    AUTH_ACCOUNT ||--o{ ORDER : "ownerUid"
    ORDER ||--|{ ORDER_ITEM : "items[]"
    PRODUCT ||--o{ ORDER_ITEM : "productId"
    AUTH_ACCOUNT ||--o{ ADMIN_AUDIT : "actorUid"
    AUTH_ACCOUNT ||--o{ ADMIN_AUDIT : "targetUid"
    AUTH_ACCOUNT {
        string uid PK
        string email
        string displayName
        boolean emailVerified
        boolean disabled
    }
    USER_PROFILE {
        string uid PK
        string name
        string email
        boolean emailVerified
        string status
        timestamp updatedAt
    }
    ADMIN_ROLE {
        string uid PK
        boolean enabled
    }
    PRODUCT {
        string id PK
        string name
        string description
        string category
        long priceKurus
        int stock
        boolean isOnSale
        list imageUrls
    }
    ORDER {
        string id PK
        string ownerUid FK
        string customerName
        string status
        long totalKurus
        timestamp createdAt
        timestamp updatedAt
    }
    ORDER_ITEM {
        string productId FK
        string name
        int quantity
        long priceKurus
    }
    ADMIN_AUDIT {
        string id PK
        string actorUid FK
        string targetUid FK
        string action
        string result
        timestamp createdAt
        timestamp finishedAt
    }
```

`users` profilleri doğrulanmış hesaplarda sunucu tarafından eşitlenir. Mevcut eski hesaplar belge oluşturulmadan da aktif kabul edilir; admin listesi doğrudan Authentication'dan gelir. Silinen hesapta sadece uid/status/updatedAt alanlarını içeren bir tombstone bırakılır. `admins` belgelerini uygulama yazamaz; ilk admin Firebase Console'dan atanır.

Sepet ve favoriler UID bazlı SharedPreferences'ta saklanır; cihazlar arası eşitleme yoktur. Kamp alanları ve yerel ürün çizimleri uygulamanın assets/drawable kaynaklarındadır. Firestore yedeğinin parçası değillerdir.

```mermaid
flowchart TD
    A[Kullanıcı giriş yapar] --> B{E-posta doğrulanmış mı?}
    B -- Hayır --> C[Doğrulama ekranı]
    B -- Evet --> D{Firestore hesap durumu aktif mi?}
    D -- Hayır --> E[Korunan ekranlara erişim kapanır]
    D -- Evet --> F[Mağaza / Keşfet / Sepet / Profil]
    F --> G{admins belgesi etkin mi?}
    G -- Evet --> H[Yönetim paneli]
    H --> I[Ürünler / Kullanıcılar / Siparişler / İşlem geçmişi]
    I --> J[Kullanıcı değişikliği seçilir]
    J --> K[Onay ve yönetici şifresi]
    K --> L[Firebase yeniden kimlik doğrular]
    L --> M[Sunucu ID tokenını ve rolü doğrular]
    M --> N{Hedef sıradan kullanıcı mı?}
    N -- Hayır --> O[İşlem reddedilir]
    N -- Evet --> P[İşlem başlangıcı kaydedilir]
    P --> Q[Auth hesabı ve profil durumu güncellenir]
    Q --> R[Sonuç geçmişe yazılır ve liste yenilenir]
```

Bu dosya raporun tamamı değildir. Diyagramlar, yöntem ve kaynaklarla birlikte istenen 4–6 sayfalık rapora aktarılmalıdır.
