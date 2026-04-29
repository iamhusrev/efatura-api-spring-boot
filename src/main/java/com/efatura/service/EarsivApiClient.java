package com.efatura.service;

import com.efatura.config.EarsivApiProperties;
import com.efatura.exception.EarsivApiException;
import com.efatura.exception.TestEnvironmentException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * eArşiv API'sinin düşük seviye HTTP istemcisi.
 * PHP'deki InvoiceManager::sendRequestAndGetBody() ve türev metodlarının karşılığı.
 * Tüm istekler POST + application/x-www-form-urlencoded olarak gönderilir.
 */
@Slf4j
@Service
public class EarsivApiClient {

    private static final String ERROR_KEY = "error";

    private final RestClient restClient;
    private final EarsivApiProperties properties;
    private final ObjectMapper objectMapper;

    /** Token → Cookie header map. GİB save komutları için gerekli JSESSIONID cookie'lerini tutar. */
    private final ConcurrentMap<String, String> sessionCookies = new ConcurrentHashMap<>();
    /** Bootstrap (index.jsp GET) tamamlanmış token'lar. */
    private final java.util.Set<String> bootstrappedTokens = ConcurrentHashMap.newKeySet();

    public EarsivApiClient(RestClient restClient,
                           EarsivApiProperties properties,
                           ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    /**
     * Kullanıcı adı ve şifre ile giriş yapıp token döner.
     * Aktif profile göre login komutu "login" (test) veya "anologin" (prod) olur.
     */
    @SuppressWarnings("unchecked")
    public String login(String username, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("assoscmd", properties.getLoginCommand());
        form.add("rtype", "json");
        form.add("userid", username);
        form.add("sifre", password);
        form.add("sifre2", password);
        form.add("parola", "1");

        try {
            log.info("POST {} form={}", properties.getTokenUrl(), form);
            ResponseEntity<String> entity = restClient.post()
                    .uri(properties.getTokenUrl())
                    .body(form)
                    .retrieve()
                    .toEntity(String.class);
            String raw = entity.getBody();
            log.info("RAW response body: {}", raw);
            log.info("Login Set-Cookie={}", entity.getHeaders().get(HttpHeaders.SET_COOKIE));

            Map<String, Object> response = (raw == null || raw.isBlank())
                    ? new HashMap<>()
                    : objectMapper.readValue(raw, Map.class);
            checkError(response);
            Object token = response.get("token");
            if (token == null) {
                throw new EarsivApiException("Token alınamadı", response);
            }

            List<String> setCookies = entity.getHeaders().get(HttpHeaders.SET_COOKIE);
            if (setCookies != null && !setCookies.isEmpty()) {
                List<String> entries = new java.util.ArrayList<>();
                for (String sc : setCookies) {
                    String nameValue = sc.split(";", 2)[0];
                    if (!nameValue.isBlank()) entries.add(nameValue);
                }
                if (!entries.isEmpty()) {
                    sessionCookies.put(token.toString(), String.join("; ", entries));
                }
            }
            return token.toString();
        } catch (EarsivApiException | TestEnvironmentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Login başarısız: {}", e.getMessage());
            throw new EarsivApiException("Login başarısız: " + e.getMessage(), null);
        }
    }

    /**
     * Mevcut token ile çıkış yapar.
     */
    public void logout(String token) {
        try {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("assoscmd", "logout");
            form.add("rtype", "json");
            form.add("token", token);
            Map<String, Object> response = postForm(properties.getTokenUrl(), form);
            checkError(response);
        } finally {
            sessionCookies.remove(token);
            bootstrappedTokens.remove(token);
        }
    }

    /**
     * Token için JSESSIONID session cookie'lerinin hazır olduğundan emin olur.
     * Login zaten bazı cookie'leri (.ea-web) yakalamış olabilir; bootstrap /index.jsp üzerinden
     * .ea-side cookie'sini ekler. GİB "kaydet" tarzı mutasyon komutları her ikisini de bekliyor.
     */
    private String ensureSessionCookies(String token) {
        if (bootstrappedTokens.contains(token)) {
            return sessionCookies.get(token);
        }
        synchronized (bootstrappedTokens) {
            if (bootstrappedTokens.contains(token)) {
                return sessionCookies.get(token);
            }
            bootstrapSession(token);
            bootstrappedTokens.add(token);
            return sessionCookies.get(token);
        }
    }

    private void bootstrapSession(String token) {
        try {
            List<String> cookieEntries = new java.util.ArrayList<>();
            // Login'den gelen mevcut cookie'ler varsa onları da kullan
            String existing = sessionCookies.get(token);
            if (existing != null && !existing.isBlank()) {
                for (String nv : existing.split(";")) {
                    String trimmed = nv.trim();
                    if (!trimmed.isBlank()) cookieEntries.add(trimmed);
                }
            }

            String baseUrl = properties.getBaseUrl();

            // /intragiris.html → (çoğu zaman boş ama garantiye almak için)
            captureSetCookies(baseUrl + "/intragiris.html", joinCookies(cookieEntries), cookieEntries);

            // /index.jsp?token=... → .ea-side JSESSIONID
            captureSetCookies(baseUrl + "/index.jsp?token=" + token, joinCookies(cookieEntries), cookieEntries);

            // Bu aşamada SPA'nın ilk çağrısı olan getUserSessionInfo — server-side session'ı aktive eder
            // ve ek cookie de set edebilir
            String currentCookieHeader = joinCookies(cookieEntries);
            if (currentCookieHeader != null) {
                sessionCookies.put(token, currentCookieHeader);
            }
            callGetUserSessionInfo(token, cookieEntries);

            if (cookieEntries.isEmpty()) {
                log.warn("Bootstrap session: hiç cookie yakalanamadı");
                return;
            }
            String combined = joinCookies(cookieEntries);
            log.info("Bootstrap session: combined cookie header={}", combined);
            sessionCookies.put(token, combined);
        } catch (Exception e) {
            log.error("Bootstrap session başarısız: {}", e.getMessage());
        }
    }

    private String joinCookies(List<String> entries) {
        return entries.isEmpty() ? null : String.join("; ", entries);
    }

    /**
     * GIB SPA'nın index.jsp yüklendikten sonra yaptığı ilk dispatch çağrısı.
     * Muhtemelen server-side session'ı KAYDET için hazır hale getiriyor.
     */
    @SuppressWarnings("unchecked")
    private void callGetUserSessionInfo(String token, List<String> cookieAccumulator) {
        try {
            String jpPayload = "{\"rfDataInfo\":[],\"token\":\"" + token + "\"}";
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("cmd", "getUserSessionInfo");
            form.add("callid", UUID.randomUUID().toString());
            form.add("pageName", "undefined");
            form.add("token", token);
            form.add("jp", jpPayload);

            Map<String, String> headers = new HashMap<>();
            headers.put("Referer", properties.getBaseUrl() + "/index.jsp?token=" + token);
            String existing = joinCookies(cookieAccumulator);
            if (existing != null) {
                headers.put("Cookie", existing);
            }

            log.info("Bootstrap getUserSessionInfo POST {}", properties.getDispatchUrl());
            var spec = restClient.post().uri(properties.getDispatchUrl());
            spec = spec.headers(h -> headers.forEach(h::set));
            ResponseEntity<String> entity = spec.body(form).retrieve().toEntity(String.class);
            log.info("Bootstrap getUserSessionInfo Set-Cookie={}", entity.getHeaders().get(HttpHeaders.SET_COOKIE));
            List<String> setCookies = entity.getHeaders().get(HttpHeaders.SET_COOKIE);
            if (setCookies != null) {
                for (String sc : setCookies) {
                    String nameValue = sc.split(";", 2)[0];
                    if (!nameValue.isBlank()) cookieAccumulator.add(nameValue);
                }
            }
        } catch (Exception e) {
            log.warn("Bootstrap getUserSessionInfo başarısız (devam ediliyor): {}", e.getMessage());
        }
    }

    private void captureSetCookies(String url, String existingCookieHeader, List<String> accumulator) {
        log.info("Bootstrap GET {} (with Cookie: {})", url, existingCookieHeader);
        var spec = restClient.get().uri(url);
        if (existingCookieHeader != null && !existingCookieHeader.isBlank()) {
            String cookieValue = existingCookieHeader;
            spec = spec.headers(h -> h.set("Cookie", cookieValue));
        }
        ResponseEntity<String> response = spec.retrieve().toEntity(String.class);
        List<String> setCookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        log.info("Bootstrap {} Set-Cookie={}", url, setCookies);
        if (setCookies != null) {
            for (String sc : setCookies) {
                String nameValue = sc.split(";", 2)[0];
                if (!nameValue.isBlank()) {
                    accumulator.add(nameValue);
                }
            }
        }
    }

    /**
     * Test ortamı için rastgele kullanıcı adı/şifre üretir.
     * PHP InvoiceManager::setTestCredentials() karşılığı.
     */
    public Map<String, String> getTestCredentials() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("assoscmd", "kullaniciOner");
        form.add("rtype", "json");

        Map<String, Object> response = postForm(properties.getEsignUrl(), form);
        log.info("kullaniciOner response: {}", response);
        checkError(response);
        Object userid = response.get("userid");
        if (userid == null || userid.toString().isBlank()) {
            throw new TestEnvironmentException("eArşiv test kullanıcısı alınamadı. Lütfen daha sonra deneyin.");
        }
        Map<String, String> credentials = new HashMap<>();
        credentials.put("username", userid.toString());
        credentials.put("password", "1");
        return credentials;
    }

    /**
     * Genel dispatch metodu. Tüm iş operasyonları (fatura, sorgu, iptal, vs.) bu metodla yapılır.
     *
     * @param cmd       GIB API komutu, örn. "EARSIV_PORTAL_FATURA_OLUSTUR"
     * @param pageName  GIB API sayfa adı, örn. "RG_BASITFATURA"
     * @param token     oturum token'ı
     * @param jpPayload jp parametresi için serileştirilecek nesne (genellikle Map)
     * @return API'nin döndüğü JSON gövdesi (Map)
     */
    public Map<String, Object> dispatch(String cmd, String pageName, String token, Object jpPayload) {
        String jp;
        try {
            jp = objectMapper.writeValueAsString(jpPayload);
        } catch (JsonProcessingException e) {
            throw new EarsivApiException("jp parametresi serileştirilemedi: " + e.getMessage(), null);
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("cmd", cmd);
        form.add("callid", UUID.randomUUID().toString());
        form.add("pageName", pageName);
        form.add("token", token);
        form.add("jp", jp);

        String dynamicReferer = properties.getBaseUrl() + "/index.jsp?token=" + token;
        Map<String, String> headers = new HashMap<>();
        headers.put("Referer", dynamicReferer);
        String cookieHeader = ensureSessionCookies(token);
        if (cookieHeader != null) {
            headers.put("Cookie", cookieHeader);
        }
        Map<String, Object> response = postForm(properties.getDispatchUrl(), form, headers);
        checkError(response);
        return response;
    }

    /**
     * Fatura indirme URL'ini oluşturur. PHP getDownloadURL() karşılığı — HTTP çağrısı yok.
     */
    public String buildDownloadUrl(String token, String uuid, boolean signed) {
        String onayDurumu = signed ? "Onaylandı" : "Onaylanmadı";
        return properties.getDownloadUrl()
                + "?token=" + token
                + "&ettn=" + uuid
                + "&belgeTip=FATURA"
                + "&onayDurumu=" + onayDurumu
                + "&cmd=EARSIV_PORTAL_BELGE_INDIR";
    }

    // ========== Internal ==========

    private Map<String, Object> postForm(String url, MultiValueMap<String, String> form) {
        return postForm(url, form, null);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> postForm(String url, MultiValueMap<String, String> form,
                                         Map<String, String> overrideHeaders) {
        try {
            log.info("POST {} form={}", url, form);
            var spec = restClient.post().uri(url);
            if (overrideHeaders != null) {
                spec = spec.headers(h -> overrideHeaders.forEach(h::set));
            }
            String raw = spec.body(form).retrieve().body(String.class);
            log.info("RAW response body: {}", raw);
            Map<String, Object> response = (raw == null || raw.isBlank())
                    ? new HashMap<>()
                    : objectMapper.readValue(raw, Map.class);
            return response != null ? response : new HashMap<>();
        } catch (EarsivApiException | TestEnvironmentException e) {
            throw e;
        } catch (Exception e) {
            log.error("eArşiv API isteği başarısız: {} - {}", url, e.getMessage());
            throw new EarsivApiException("eArşiv API isteği başarısız: " + e.getMessage(), null);
        }
    }

    private void checkError(Map<String, Object> response) {
        if (response == null) return;
        Object error = response.get(ERROR_KEY);
        if (error != null && !error.toString().isBlank() && !"0".equals(error.toString())) {
            throw new EarsivApiException(extractErrorMessage(response), response);
        }
        Object data = response.get("data");
        if (data instanceof String s && isErrorMessage(s)) {
            throw new EarsivApiException(s, response);
        }
    }

    private boolean isErrorMessage(String s) {
        String lower = s.toLowerCase(java.util.Locale.forLanguageTag("tr"));
        return lower.contains("başarısız") || lower.contains("hata kodu") || lower.contains("hata oluştu");
    }

    @SuppressWarnings("unchecked")
    private String extractErrorMessage(Map<String, Object> response) {
        Object messages = response.get("messages");
        if (messages instanceof List<?> list && !list.isEmpty()) {
            String joined = list.stream()
                    .filter(Map.class::isInstance)
                    .map(m -> (Map<String, Object>) m)
                    .map(m -> m.get("text"))
                    .filter(t -> t != null && !t.toString().isBlank())
                    .map(Object::toString)
                    .collect(java.util.stream.Collectors.joining(" "));
            if (!joined.isBlank()) {
                return joined;
            }
        }
        return "Sunucu taraflı bir hata oluştu!";
    }
}
