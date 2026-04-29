# Changelog

Bu projedeki tüm önemli değişiklikler bu dosyada belgelenecektir.

Format [Keep a Changelog](https://keepachangelog.com/tr/1.1.0/) esaslarına,
sürüm numaralandırması [Semantic Versioning](https://semver.org/lang/tr/) esaslarına dayanır.

## [Unreleased]

## [0.2.0] - 2026-04-14

### Added
- **`status` query param** — `GET /api/invoices?status=onayli|onaysiz|hepsi`
- README'ye "Fatura Yaşam Döngüsü" bölümü — taslak → SMS OTP → onaylı akışı

### Changed
- `InvoiceService.getInvoices` artık status filter alır (eski imza backwards-compatible kalır)
- InvoiceController JavaDoc'larına SMS onay akış notu

## [0.1.0] - 2026-04-13

İlk public release.

### Added
- **Authentication:** VKN/TCKN + şifre ile login, test ortamı için otomatik credential, logout
- **Invoices:** Taslak fatura oluşturma, listeleme (kestiğin + kesilen), tek fatura detayı, iptal
- **Invoice çıktıları:** HTML ve PDF (openhtmltopdf), download URL
- **Company:** VKN/TCKN ile firma sorgulama
- **User Info:** Kullanıcı profili getirme ve güncelleme
- **SMS:** SMS doğrulama başlatma ve kod doğrulama
- **Swagger UI:** `/swagger-ui.html` ile interaktif API dokümantasyonu
- **Spring Profiles:** `test` (GİB test portal) ve `prod` (GİB canlı portal) profilleri
- **Stateless auth:** `X-Earsiv-Token` header tabanlı, server-side session yok
- **Merkezi hata yönetimi:** `@RestControllerAdvice` ile tutarlı error response formatı
- **Mapper katmanı:** İngilizce DTO ↔ Türkçe GİB key otomatik dönüşümü
- **Postman collection:** Tüm endpoint'ler, token auto-capture script'i, pre-request guard
- **Dokümantasyon:** Türkçe README, PROJECT_STRUCTURE.md, DISCLAIMER.md

### Tech Stack
- Java 17+, Spring Boot 3.4.4, Maven
- Spring `RestClient` (JDK HttpClient)
- `openhtmltopdf-pdfbox` 1.0.10, `jsoup` 1.17.2
- SpringDoc OpenAPI 2.8.6, Lombok, Jakarta Validation
- JUnit 5 + Mockito

[Unreleased]: https://github.com/iamhusrev/efatura-api-spring-boot/compare/v0.2.0...HEAD
[0.2.0]: https://github.com/iamhusrev/efatura-api-spring-boot/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/iamhusrev/efatura-api-spring-boot/releases/tag/v0.1.0
