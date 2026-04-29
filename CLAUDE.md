# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repo Layout

Spring Boot 3.4.4 / Java 17 backend (Maven). Frontend (Next.js 15 / React 19 / Tailwind v4) lives in a separate repo (`efatura-web`).

`PROJECT_STRUCTURE.md` contains detailed package breakdown and flow diagrams. `README.md` documents endpoints and environment setup (both in Turkish).

## Common Commands

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test     # Run against GİB test portal (port 8080)
mvn spring-boot:run -Dspring-boot.run.profiles=prod     # Run against GİB live portal (port 8080)
SERVER_PORT=9000 mvn spring-boot:run -Dspring-boot.run.profiles=test  # Custom port
mvn test                                                 # Run all tests
mvn test -Dtest=InvoiceServiceTest                       # Single test class
mvn test -Dtest=InvoiceServiceTest#methodName           # Single test method
mvn clean package                                        # Build JAR (target/efatura-api-1.0.0-SNAPSHOT.jar)
java -jar target/efatura-api-*.jar --spring.profiles.active=test --SERVER_PORT=8080
```

Active Spring profile must always be set (`test` or `prod`) — they resolve different GİB `base-url` and `login-command` in `application-{profile}.yml`. There is no sensible default.

Server port defaults to `8080` and can be overridden via `SERVER_PORT` environment variable.

## Architecture

Classic three-layer: `controller/` → `service/` → `EarsivApiClient` → GİB dispatch API. The client sits below all services and is the **single choke point** for outbound calls to `/earsiv-services/dispatch` — POST form-urlencoded with `token`, `command`, `pageName`, `jp` (JSON payload). Common failure responses (`NullData`, invalid UUID) are translated to typed exceptions here.

### The Turkish/English key problem

GİB expects Turkish JSON keys (`malHizmet`, `miktar`, `birimFiyat`, etc.). The public API exposes English DTOs. The `mapper/` layer (`InvoiceMapper`, `UserInfoMapper`) does bidirectional key translation between DTO ↔ GİB payload. **This is not cosmetic** — if you add a new field to `Invoice` / `InvoiceLineItem` / `UserInformation`, you must also wire it into the corresponding mapper in both directions, otherwise it silently drops.

### Stateless auth

Server holds no session. Every non-auth endpoint reads `X-Earsiv-Token` via `@RequestHeader` on the controller, passes it down, and `EarsivApiClient` forwards it to GİB. Adding a new endpoint that talks to GİB means adding this header param — there is no filter that injects it.

### Invoice lifecycle (important for any invoice-related change)

Invoices are created as drafts (`onayDurumu: "Onaylanmadı"`), then confirmed via SMS OTP through `/api/sms/send` + `/api/sms/verify`. Only after verification can signed HTML/PDF be fetched (`?signed=true`). `GET /api/invoices?status=onaysiz|onayli|hepsi` filters on this state.

### PDF generation

GİB returns raw HTML that is **not XHTML-compliant** (unescaped `&`, unclosed tags). `InvoiceService.getInvoicePdf` first parses through jsoup, re-serializes as XHTML, then feeds openhtmltopdf. Don't hand GİB HTML directly to the PDF renderer.

### Exception handling

`GlobalExceptionHandler` (`@RestControllerAdvice`) maps typed exceptions to HTTP statuses — `EarsivApiException` → 502, `NullDataException` → 404, `InvalidUuidException` → 400, `TestEnvironmentException` → 400 (thrown when `/api/auth/test-credentials` is called under the `prod` profile), `MethodArgumentNotValidException` → 400. Response shape is always `{ status, error, message }`. Throw a typed exception rather than building an error response manually.

## Adding an Endpoint

Follow the chain: `Controller` (with `@RequestHeader("X-Earsiv-Token")` + `@Valid` DTO) → `Service` (business logic, calls mapper) → `Mapper` (only if new DTO fields need EN↔TR translation) → `EarsivApiClient` (only if a new GİB `command` is needed). Add a test under `src/test/java/com/efatura/`, update the Postman collection in `postman/`, and add the row to the endpoint table in `README.md`.

## Turkish first

All user-facing docs, commit messages in history, and API examples are in Turkish. Preserve that when editing README, CHANGELOG, or PROJECT_STRUCTURE. Code identifiers and Javadoc are English.
