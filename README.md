# E-Pin Store — Dijital Oyun Kodu Satış Platformu

Java Spring Boot, PostgreSQL, Firebase Authentication ve Vanilla HTML/CSS/JavaScript kullanılarak geliştirilmiş full-stack dijital E-Pin mağazası uygulamasıdır. Kullanıcıların dijital oyun kodlarını inceleyip satın alabildiği, ürünlere soru sorabildiği ve destek talebi oluşturabildiği; yöneticilerin ise ürün, stok, soru-cevap ve destek süreçlerini tek panelden yönetebildiği rol tabanlı bir mimari sunar.

## Kullanılan Teknolojiler

* **Backend:** Java 21, Spring Boot 4.2.0, Spring Security, Spring Data JPA (Hibernate), Maven
* **Veritabanı:** PostgreSQL (`ecommdb`)
* **Kimlik Doğrulama & Yetkilendirme:** Firebase Authentication & Firebase Admin SDK (JWT Token Doğrulama)
* **Frontend:** HTML5, CSS3, Vanilla JavaScript (ES Modules)

## Temel Özellikler

* **Misafir Kullanıcılar:** Mağazadaki tüm E-Pin ürünlerini görüntüleyebilir, oyun kategorilerine göre (`Valorant`, `League of Legends`, `Steam`, `PUBG`) filtreleme yapabilir ve ürünlere sorulan soruları inceleyebilir.
* **Kayıtlı Müşteriler (`USER`):**
  * Firebase Authentication üzerinden e-posta ve şifre ile kayıt olup giriş yapabilir.
  * Stokta bulunan ürünleri satın alabilir; işlem sırasında stok otomatik düşülür ve benzersiz `EPIN-XXXX-XXXX-XXXX` dijital kodu üretilir.
  * Geçmiş siparişlerini ve satın aldığı E-Pin kodlarını **Siparişlerim** sekmesinden görüntüleyebilir.
  * Ürün detay penceresinden satıcıya soru sorabilir ve **Destek Taleplerim** sekmesinden destek mesajı oluşturabilir.
* **Yöneticiler (`ADMIN`):**
  * Mağazaya yeni E-Pin ürünü ekleyebilir, mevcut ürünlerin stok miktarını güncelleyebilir veya ürünleri silebilir.
  * Müşterilerin ürünlere sorduğu soruları ve genel destek taleplerini **Admin Paneli** üzerinden yanıtlayabilir.

## Proje Klasör Yapısı

```text
epin-store-project/
├── README.md
└── SourceCode/
    ├── backend/
    │   ├── pom.xml
    │   └── src/main/
    │       ├── java/backend/
    │       │   ├── controller/   # REST API uç noktaları
    │       │   ├── dto/          # İstek doğrulama (Validation) nesneleri
    │       │   ├── entity/       # PostgreSQL veritabanı tabloları
    │       │   ├── exception/    # Merkezi hata yönetimi (GlobalExceptionHandler)
    │       │   ├── repository/   # Spring Data JPA arayüzleri
    │       │   ├── security/     # Firebase JWT filtresi ve rol tabanlı erişim kuralları
    │       │   └── service/      # İş mantığı ve @Transactional satın alma akışı
    │       └── resources/
    │           └── application.properties
    └── frontend/
        ├── index.html            # Mağaza, sipariş, destek ve admin paneli arayüzü
        ├── style.css             # Responsive arayüz stilleri
        ├── app.js                # Backend REST API ve oturum yönetimi
        └── firebase-config.js    # Firebase Web SDK yapılandırması
```

## REST API Uçları

| Metot | Uç Nokta (Endpoint) | Yetki | Açıklama |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Herkese Açık | Tüm ürünleri listeler (`?category=` ile filtrelenebilir) |
| `POST` | `/api/products` | `ADMIN` | Mağazaya yeni ürün ekler |
| `PATCH` | `/api/products/{id}/stock` | `ADMIN` | Ürünün stok miktarını günceller |
| `DELETE` | `/api/products/{id}` | `ADMIN` | Ürünü mağazadan siler |
| `GET` | `/api/users/me` | Giriş Yapmış | Oturum açan kullanıcının profil ve rol bilgisini döner |
| `POST` | `/api/orders` | Giriş Yapmış | Stok kontrolü yaparak satın alma gerçekleştirir ve E-Pin üretir |
| `GET` | `/api/orders/my` | Giriş Yapmış | Kullanıcının geçmiş siparişlerini listeler |
| `GET` | `/api/questions/product/{id}` | Herkese Açık | İlgili ürüne ait soru ve yanıtları getirir |
| `POST` | `/api/questions` | Giriş Yapmış | Ürüne yeni soru gönderir |
| `PUT` | `/api/questions/{id}/answer` | `ADMIN` | Müşteri sorusunu yanıtlar |
| `POST` | `/api/support` | Giriş Yapmış | Yeni destek talebi oluşturur |
| `GET` | `/api/support/my` | Giriş Yapmış | Kullanıcının kendi destek taleplerini listeler |
| `GET` | `/api/support` | `ADMIN` | Tüm destek taleplerini listeler |
| `PUT` | `/api/support/{id}/reply` | `ADMIN` | Destek talebine yönetici yanıtı ekler |

## Kurulum ve Çalıştırma

1. **Veritabanı Hazırlığı:** PostgreSQL sunucusunda `ecommdb` adında bir veritabanı oluşturun ve `SourceCode/backend/src/main/resources/application.properties` dosyasındaki kullanıcı adı/şifre ayarlarını kendi ortamınıza göre düzenleyin.
2. **Firebase Gizli Anahtarı:** Firebase Console üzerinden oluşturduğunuz Service Account anahtar dosyasının adını `serviceAccountKey.json` olarak değiştirip `SourceCode/backend/src/main/resources/` dizinine kopyalayın.
3. **Backend Sunucusunu Başlatma:** `BackendApplication.java` sınıfını çalıştırarak API sunucusunu `http://localhost:8080` portunda ayağa kaldırın.
4. **Frontend Arayüzünü Açma:** `SourceCode/frontend/index.html` dosyasını VS Code Live Server veya yerel bir HTTP sunucusu (`python -m http.server 5500`) üzerinden tarayıcıda açın.
5. **Admin Yetkisi Verme:** Kayıt olan bir hesaba yönetici yetkisi tanımlamak için PostgreSQL üzerinde şu sorguyu çalıştırın:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'admin@epinstore.com';
   ```