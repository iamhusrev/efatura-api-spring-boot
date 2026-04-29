# Proje Yapısı

Bu belge, **eFatura API** projesinin iç yapısını, sorumluluk dağılımını ve genişletme prensiplerini anlatır. Kod tabanı Spring Boot standart katmanlı mimarisini izler.

## İçindekiler

- [Katman Mimarisi](#katman-mimarisi)
- [Request/Response Akışı](#requestresponse-akışı)
- [Dizin Ağacı](#dizin-ağacı)
- [Paket Sorumlulukları](#paket-sorumlulukları)
- [Önemli Sınıflar](#önemli-sınıflar)
- [Authentication](#authentication)
- [Konfigürasyon Dosyaları](#konfigürasyon-dosyaları)
- [Model ve Enum Organizasyonu](#model-ve-enum-organizasyonu)
- [Exception Handling](#exception-handling)
- [Test Yapısı](#test-yapısı)
- [Yeni Endpoint Ekleme Rehberi](#yeni-endpoint-ekleme-rehberi)

---

## Katman Mimarisi

Üç katmanlı klasik yapı + düşük seviye HTTP istemcisi:

```
┌────────────────────────────────────────────────────────┐
│                    HTTP İstemcisi                      │
│            (Postman, Swagger, React, ...)              │
└──────────────────────────┬─────────────────────────────┘
                           │ X-Earsiv-Token
                           ▼
┌────────────────────────────────────────────────────────┐
│  @RestController  (controller/)                        │
│  ─ Request validation, DTO bind, status kodları        │
└──────────────────────────┬─────────────────────────────┘
                           ▼
┌────────────────────────────────────────────────────────┐
│  @Service         (service/)                           │
│  ─ İş mantığı, mapper kullanımı                        │
└──────────────────────────┬─────────────────────────────┘
                           ▼
┌────────────────────────────────────────────────────────┐
│  EarsivApiClient  (service/EarsivApiClient.java)       │
│  ─ GIB dispatch endpoint'ine POST form request         │
│  ─ Ortak hata yakalama (NullData, Invalid UUID)        │
└──────────────────────────┬─────────────────────────────┘
                           ▼
            GIB eArşiv portal (HTTP)
```

**Çapraz kesen bileşenler:**
- **`mapper/`** — Service katmanında çağrılır, EN DTO ↔ TR GIB key dönüşümü
- **`exception/`** — `GlobalExceptionHandler` @RestControllerAdvice olarak controller'lar önünde
- **`config/`** — Uygulama başlangıcında bean'ler (RestClient, properties)

---

## Request/Response Akışı

```
1. Client ─── POST /api/invoices + JSON (EN key) ──→ InvoiceController
2. InvoiceController ─── @Valid + DTO ────────────→ InvoiceMapper
3. InvoiceMapper ─── EN → TR key mapping ─────────→ InvoiceService
4. InvoiceService ─── iş mantığı ─────────────────→ EarsivApiClient
5. EarsivApiClient ─── form POST ─────────────────→ GIB /earsiv-services/dispatch
6. GIB ─── TR JSON response ──────────────────────→ EarsivApiClient
7. EarsivApiClient ─── raw map ───────────────────→ InvoiceService
8. InvoiceService ─── mapper ile DTO'ya sar ──────→ InvoiceController
9. InvoiceController ─── ResponseEntity.ok ───────→ Client (EN JSON)
```

**Not:** GIB API her zaman Türkçe key'ler bekler (`malHizmet`, `miktar`, `birimFiyat` vs.). Mapper katmanı istemciden gelen İngilizce DTO'ları bu key'lere çevirir, dönen yanıtları İngilizce'ye geri mapler.

---

## Dizin Ağacı

```
efatura-api-spring-boot/
├── src/
│   ├── main/
│   │   ├── java/com/efatura/
│   │   │   ├── EfaturaApplication.java         # @SpringBootApplication
│   │   │   │
│   │   │   ├── config/                         # Konfigürasyon bean'leri
│   │   │   │   ├── EarsivApiProperties.java    # @ConfigurationProperties
│   │   │   │   ├── JacksonConfig.java          # USE_STD_BEAN_NAMING
│   │   │   │   ├── OpenApiConfig.java          # Swagger özelleştirme
│   │   │   │   └── RestClientConfig.java       # HTTP client bean
│   │   │   │
│   │   │   ├── controller/                     # REST endpoint'leri
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── CompanyController.java
│   │   │   │   ├── InvoiceController.java
│   │   │   │   ├── SmsVerificationController.java
│   │   │   │   └── UserInfoController.java
│   │   │   │
│   │   │   ├── service/                        # İş mantığı
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── CompanyService.java
│   │   │   │   ├── EarsivApiClient.java        # ★ Düşük seviye GIB dispatch
│   │   │   │   ├── InvoiceService.java
│   │   │   │   ├── SmsVerificationService.java
│   │   │   │   └── UserInfoService.java
│   │   │   │
│   │   │   ├── mapper/                         # EN ↔ TR key dönüşümü
│   │   │   │   ├── InvoiceMapper.java
│   │   │   │   └── UserInfoMapper.java
│   │   │   │
│   │   │   ├── model/                          # Domain + DTO + enum
│   │   │   │   ├── Invoice.java                # 47 alan
│   │   │   │   ├── InvoiceLineItem.java
│   │   │   │   ├── InvoiceSummary.java
│   │   │   │   ├── UserInformation.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── request/                # 6 request DTO
│   │   │   │   │   └── response/               # 8 response DTO
│   │   │   │   └── enums/
│   │   │   │       ├── Country.java            # 265 ülke
│   │   │   │       ├── CurrencyType.java       # 167 para birimi
│   │   │   │       ├── InvoiceType.java        # 8 tip (SATIS, IADE, ...)
│   │   │   │       └── UnitType.java           # 46 birim (C62, KGM, ...)
│   │   │   │
│   │   │   └── exception/                      # Hata yönetimi
│   │   │       ├── EarsivApiException.java
│   │   │       ├── GlobalExceptionHandler.java # @RestControllerAdvice
│   │   │       ├── InvalidUuidException.java
│   │   │       ├── NullDataException.java
│   │   │       └── TestEnvironmentException.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml                 # Ortak konfig
│   │       ├── application-test.yml            # Test profili override
│   │       └── application-prod.yml            # Prod profili override
│   │
│   └── test/java/com/efatura/                  # JUnit 5 + Mockito
│       ├── EfaturaApplicationTests.java
│       ├── mapper/
│       │   ├── InvoiceMapperTest.java
│       │   └── UserInfoMapperTest.java
│       └── service/
│           └── InvoiceServiceTest.java
│
├── postman/                                    # Postman collection
│   ├── efatura-api.postman_collection.json
│   └── efatura-local.postman_environment.json
│
├── pom.xml
├── README.md
├── DISCLAIMER.md
├── PROJECT_STRUCTURE.md                        # (bu dosya)
├── CHANGELOG.md
└── LICENSE
```

---

## Paket Sorumlulukları

| Paket | Sorumluluk | Önemli Sınıflar |
|---|---|---|
| `config/` | Spring context bean'leri, property binding | `EarsivApiProperties`, `RestClientConfig`, `OpenApiConfig`, `JacksonConfig` |
| `controller/` | HTTP endpoint'leri, request validation | `InvoiceController`, `AuthController` |
| `service/` | İş kuralları, orchestration | `InvoiceService`, `EarsivApiClient` |
| `mapper/` | EN↔TR key dönüşümü | `InvoiceMapper`, `UserInfoMapper` |
| `model/` | Domain sınıfları | `Invoice`, `InvoiceLineItem`, `UserInformation` |
| `model/dto/request/` | Gelen istek DTO'ları | `CreateInvoiceRequest`, `LoginRequest` |
| `model/dto/response/` | Giden yanıt DTO'ları | `InvoiceResponse`, `InvoiceListResponse` |
| `model/enums/` | Sabit liste enum'ları | `UnitType`, `CurrencyType`, `InvoiceType` |
| `exception/` | Özel exception'lar + global handler | `GlobalExceptionHandler`, `EarsivApiException` |

---

## Önemli Sınıflar

### `EarsivApiClient` — Düşük Seviye GIB İletişimi
- Tüm GIB dispatch çağrılarının tek giriş noktası
- `RestClient` ile `application/x-www-form-urlencoded` POST atar
- Ortak hata yakalama: `NullData` cevabı gelirse `NullDataException` fırlatır
- `token` + `command` + `pageName` + `jp` (JSON payload) formunu hazırlar

### `InvoiceService` — Fatura İş Mantığı
- CRUD: `createDraftInvoice`, `getInvoice`, `getInvoices`, `getInvoicesIssuedToMe`, `cancelInvoice`
- Çıktı: `getInvoiceHtml`, `getInvoicePdf` (openhtmltopdf ile), `buildDownloadUrl`
- Service içinde `InvoiceMapper` çağırır, GIB yanıtını DTO'ya sarar

### `InvoiceMapper` / `UserInfoMapper` — Key Dönüşümü
- İngilizce DTO alanlarını (örn. `productName`) GIB'in beklediği Türkçe key'lere (`malHizmet`) çevirir
- Yanıt yönünde tersine map (TR → EN)
- `ItemOrServiceTotalPrice`, `kdvOrani` gibi hesaplama alanları korunur

### `AuthService` — Token Yönetimi
- `login(username, password)` → GIB assos-login endpoint'i → token
- `logout(token)` → GIB logout → 204 döner
- Test ortamı için `fetchTestCredentials()` otomatik kullanıcı sağlar

### `GlobalExceptionHandler` — Merkezi Hata Yönetimi
- `@RestControllerAdvice`
- `EarsivApiException` → 502 Bad Gateway
- `NullDataException` → 404 Not Found
- `InvalidUuidException` → 400 Bad Request
- `MethodArgumentNotValidException` → 400 + alan bazlı hata mesajları

---

## Authentication

**Stateless token-based auth.** Sunucu token saklamaz.

```
┌──────────┐                                      ┌──────────┐
│  Client  │                                      │   GIB    │
└────┬─────┘                                      └────┬─────┘
     │  POST /api/auth/login  {user, pass}             │
     │  ───────────────────────────▶                   │
     │                       │                         │
     │                       │  POST assos-login       │
     │                       │  ───────────▶           │
     │                       │                         │
     │                       │  ◀─── {token}           │
     │  ◀─── {token, user}   │                         │
     │                       │                         │
     │  POST /api/invoices                             │
     │  Header: X-Earsiv-Token: {token}                │
     │  ─────────────────────────▶                     │
     │                       │  dispatch + token       │
     │                       │  ───────────▶           │
     │                       │  ◀─── yanıt             │
     │  ◀─── JSON response   │                         │
```

**`X-Earsiv-Token` header** her istekte controller tarafından `@RequestHeader` ile alınır ve service'e geçirilir. Servis `EarsivApiClient` üzerinden GIB'e gönderir.

---

## Konfigürasyon Dosyaları

| Dosya | Amaç |
|---|---|
| `application.yml` | Ortak konfig: port, GIB path'leri, Swagger, logging |
| `application-test.yml` | Test profili: `login-command: login`, test URL |
| `application-prod.yml` | Prod profili: `login-command: anologin`, canlı URL |

Aktif profil seçimi:
```bash
--spring.profiles.active=test
# veya
java -Dspring.profiles.active=prod ...
# veya environment
SPRING_PROFILES_ACTIVE=test
```

---

## Model ve Enum Organizasyonu

### Domain Sınıfları (`model/`)
- **`Invoice`** — 47 alanlı full invoice modeli
- **`InvoiceLineItem`** — Tek fatura kalemi (mal/hizmet satırı)
- **`InvoiceSummary`** — Listeleme yanıtlarında kullanılan özet
- **`UserInformation`** — GIB profil bilgisi

### DTO'lar (`model/dto/`)
- **request/** — `LoginRequest`, `CreateInvoiceRequest`, `CancelInvoiceRequest`, `InvoiceQueryRequest`, `SmsVerifyRequest`, `UserInfoUpdateRequest`
- **response/** — `InvoiceResponse`, `InvoiceListResponse`, `CompanyInfoResponse`, `TokenResponse`, `SmsInitResponse`, `DownloadUrlResponse`, `UserInfoResponse`, `ApiErrorResponse`

### Enum'lar (`model/enums/`)
- **`InvoiceType`** (8): `SATIS`, `IADE`, `TEVKIFAT`, `ISTISNA`, `OZELMATRAH`, `IHRACKAYITLI`, `KDV`, `DIGER`
- **`UnitType`** (46): `C62` (adet), `KGM` (kg), `LTR`, `MTR`, ...
- **`CurrencyType`** (167): ISO 4217 kodları (TRY, USD, EUR, ...)
- **`Country`** (265): ISO ülke kodları

---

## Exception Handling

| Exception | HTTP Status | Ne Zaman |
|---|---|---|
| `EarsivApiException` | 502 | GIB taraflı hata (timeout, hatalı cevap) |
| `NullDataException` | 404 | GIB "veri yok" dönerse |
| `InvalidUuidException` | 400 | ETTN format hatası |
| `TestEnvironmentException` | 400 | Prod profilde test-credentials çağrısı |
| `MethodArgumentNotValidException` | 400 | DTO validation hatası (`@Valid`) |

Tüm yanıtlar `{ "status": ..., "error": ..., "message": ... }` formatında döner.

---

## Test Yapısı

```
src/test/java/com/efatura/
├── EfaturaApplicationTests.java      # Context load smoke test
├── mapper/
│   ├── InvoiceMapperTest.java        # EN↔TR key dönüşüm testleri
│   └── UserInfoMapperTest.java       # User info mapping testleri
└── service/
    └── InvoiceServiceTest.java       # Mockito ile business logic testleri
```

**Çalıştırma:**
```bash
mvn test
```

---

## Yeni Endpoint Ekleme Rehberi

Örnek: `GET /api/invoices/{uuid}/stats` endpoint'i eklemek istiyorsun.

### 1. Controller metodu ekle
```java
// InvoiceController.java
@GetMapping("/{uuid}/stats")
@Operation(summary = "Fatura istatistikleri")
public ResponseEntity<InvoiceStatsResponse> getStats(
        @RequestHeader("X-Earsiv-Token") String token,
        @PathVariable String uuid) {
    return ResponseEntity.ok(invoiceService.getStats(token, uuid));
}
```

### 2. Response DTO oluştur
```java
// model/dto/response/InvoiceStatsResponse.java
@Data
@Builder
public class InvoiceStatsResponse {
    private int lineItemCount;
    private BigDecimal totalAmount;
    ...
}
```

### 3. Service metodu yaz
```java
// InvoiceService.java
public InvoiceStatsResponse getStats(String token, String uuid) {
    InvoiceResponse inv = getInvoice(token, uuid);
    return InvoiceStatsResponse.builder()
            .lineItemCount(inv.getItemOrServiceList().size())
            ...
            .build();
}
```

### 4. Test yaz
```java
// InvoiceServiceTest.java
@Test
void getStats_computesCorrectTotals() { ... }
```

### 5. Postman collection'a ekle
`postman/efatura-api.postman_collection.json` içinde Invoices klasörüne yeni item.

### 6. README'deki endpoint tablosunu güncelle
