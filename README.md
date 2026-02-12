## Product Review System (Spring Boot)

Bu proje, ürünler için yorum (review) yazabildiğim, puan verebildiğim ve ürünlerin ortalama puanlarını otomatik hesaplatabildiğim bir **öğrenme amaçlı backend** uygulamasıdır. Hem Spring Boot mimarisini hem de JWT tabanlı güvenliği pratik ederek geliştirdim.

### Amaçlarım

- Spring Boot ile katmanlı mimariyi (controller–service–repository) öğrenmek
- JPA/Hibernate ile entity–relation mantığını pekiştirmek
- JWT ile kimlik doğrulama ve yetkilendirme akışını anlamak
- Temiz, okunabilir ve genişletilebilir bir proje yapısı kurmak

### Kullandığım Teknolojiler

- **Java 17**
- **Spring Boot** (Web, Data JPA, Security, Validation)
- **H2 Database** (geliştirme ortamı için)
- **Lombok**
- **JWT (io.jsonwebtoken)**
- Maven

---

## Mimari ve Paket Yapısı

Uygulamayı katmanlı ve okunabilir olacak şekilde yapılandırdım:

- `controller`  
  - HTTP endpoint'leri içeriyor (`AuthController`, `ProductController`, `ReviewController`).
- `service`  
  - İş kurallarını barındırıyor (`AuthService`, `ProductService`, `ReviewService` ve implementasyonları).
- `repository`  
  - Veritabanı erişimini yönetiyor (`UserRepository`, `ProductRepository`, `ReviewRepository`).
- `entity`  
  - Veritabanı tablolarını temsil eden sınıflar (`User`, `Product`, `Review`).
- `dto`  
  - Dış dünya ile veri alışverişi için request/response modelleri.
- `security`  
  - JWT üretimi, filtreler ve `SecurityConfig` yapılandırması.
- `exception`  
  - Özel exception sınıfları ve global exception handler.

Bu yapı sayesinde hem okunabilirliği hem de bakımını kolaylaştırmayı hedefledim.

---

## Frontend (Basit SPA Arayüzü)

Backend'in üzerine modern ve sade bir **SPA tarzı** arayüz ekledim. Bu arayüz, Spring Boot'un `static` klasöründen servis edilen klasik bir HTML+JS uygulaması:

- `src/main/resources/static/index.html`
- `src/main/resources/static/assets/js/main.js`
- `src/main/resources/static/assets/js/api.js`
- `src/main/resources/static/assets/js/components.js`

Öne çıkan özellikler:

- Ürün listesini ve ürün detayını API üzerinden çekip ekranda gösterme
- Ürüne ait review'ları listeleme
- Login / register formları ile JWT token alma ve localStorage'da saklama
- Auth gerektiren isteklerde (review ekleme/güncelleme/silme gibi) header'a otomatik token ekleme
- Basit ama modern, responsive sayfa düzeni

---

## Kurulum ve Çalıştırma

### Gereksinimler

- Java 17 veya üzeri
- Maven
- Bir IDE (Eclipse / IntelliJ IDEA / VS Code)

### Projeyi Çalıştırma

Komut satırından:

```bash
mvn clean install
mvn spring-boot:run
```

veya IDE üzerinden:

- `ReviewAppApplication` sınıfını bularak **Run** ediyorum.

Varsayılan adresler:

- Uygulama: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:reviewdb`
  - Username: `sa`
  - Password: (boş)

---

## Güvenlik ve Roller

Projede JWT tabanlı bir güvenlik yapısı kullandım. Login olan kullanıcıya bir JWT token üretiyorum ve bu token ile korunan endpoint'lere erişim sağlanıyor.

### Roller

- `USER`
- `ADMIN`

### Endpoint Erişim Kuralları

- **Public (herkese açık):**
  - `POST /api/v1/auth/register`
  - `POST /api/v1/auth/login`
  - `GET /api/v1/products`
  - `GET /api/v1/products/{id}`
  - `GET /api/v1/products/{id}/reviews`

- **USER / ADMIN:**
  - `POST /api/v1/reviews`
  - `PUT /api/v1/reviews/{id}`
  - `DELETE /api/v1/reviews/{id}` (kendi yorumu veya admin ise)

- **Sadece ADMIN:**
  - `POST /api/v1/products`
  - `PUT /api/v1/products/{id}`

Yetkilendirme hem `SecurityConfig` içinde path bazlı, hem de bazı noktalarda service/controller katmanında ek kontrol mantıklarıyla sağlanıyor.

---

## Örnek API İstekleri

Aşağıdaki örnekleri Postman/Insomnia ile test ederek akışı doğruladım.

### 1. Kayıt Olma (Register)

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "ahmet123",
  "email": "ahmet@example.com",
  "password": "password123",
  "firstName": "Ahmet",
  "lastName": "Yılmaz"
}
```

### 2. Giriş (Login) ve Token Alma

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "ahmet123",
  "password": "password123"
}
```

Dönen yanıttaki `token` alanını Authorization header'ında kullanıyorum:

```http
Authorization: Bearer <token>
```

### 3. Ürün Ekleme (ADMIN)

```http
POST /api/products
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "iPhone 15 Pro",
  "description": "Apple'ın yeni telefonu",
  "category": "Elektronik",
  "price": 49999.99
}
```

### 4. Review Yazma (USER)

```http
POST /api/reviews
Authorization: Bearer <token>
Content-Type: application/json

{
  "productId": 1,
  "rating": 5,
  "comment": "Harika bir ürün, çok memnun kaldım!"
}
```

### 5. Ürün Detayı ve Rating Kontrolü

```http
GET /api/products/1
```

Bu istek ile ürünün `averageRating` ve `reviewCount` alanlarının review'lara göre otomatik güncellendiğini görebiliyorum.

---

## Test Senaryoları (Kısa Özet)

Projeyi doğrulamak için temel olarak şu senaryoları test ettim:

- Kullanıcı kaydı ve login akışı (token üretimi ve doğrulama)
- Public endpoint'lerin tokensız çalışması
- Protected ve admin-only endpoint'lerin sadece yetkili kullanıcılarla çalışması
- Ürünlere review yazma/güncelleme/silme
- Review sonrası ürün `averageRating` ve `reviewCount` değerlerinin güncellenmesi
- Validation ve global exception handling ile anlamlı hata mesajları dönmesi

### Unit Test Altyapısı

Backend tarafında JUnit 5 ve Mockito ile **servis katmanına yönelik unit testler** eklemeye başladım:

- `ReviewServiceImpl` için:
  - `createReview` metodu:
    - Geçerli istekle başarılı review oluşturma
    - Aynı kullanıcının aynı ürüne ikinci kez yorum atma denemesinde `DuplicateResourceException` fırlatılması
    - Kullanıcı bulunamadığında `ResourceNotFoundException` fırlatılması


Bu testlerde repository ve diğer servis bağımlılıklarını mock'layarak sadece iş kurallarını izole şekilde test ediyorum. İlerleyen aşamada kapsamı artırıp, repository ve API seviyesinde entegrasyon testleri de eklemeyi planlıyorum.

---

## Gelecek Geliştirmeler

Bu projeyi bir temel olarak gördüğüm için ileride ekleyebileceğim bazı geliştirmeler:

- Unit test kapsamını genişletmek ve integration test'ler eklemek
- Swagger / OpenAPI ile otomatik API dokümantasyonu
- Pagination ve filtreleme (kategoriye göre ürün arama vb.)
- Gerçek PostgreSQL entegrasyonu ve Docker ile containerize etme

Bu haliyle proje hem benim için güzel bir öğrenme alanı hem de portföyümde yer verebileceğim temiz bir Spring Boot backend örneği oldu.

