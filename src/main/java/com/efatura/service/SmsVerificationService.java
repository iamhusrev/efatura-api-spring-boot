package com.efatura.service;

import com.efatura.exception.EarsivApiException;
import com.efatura.model.dto.response.SmsInitResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SMS doğrulama servisi.
 * PHP sendSMSVerification() ve verifySMSCode() karşılığı.
 */
@Service
@RequiredArgsConstructor
public class SmsVerificationService {

    private final EarsivApiClient apiClient;

    /**
     * Önce kullanıcının telefon numarasını sorgular, sonra SMS gönderir.
     * operationId (oid) döner.
     */
    @SuppressWarnings("unchecked")
    public SmsInitResponse initializeAndSendSms(String token, String phoneOverride) {
        String phone = phoneOverride;
        if (phone == null || phone.isBlank()) {
            Map<String, Object> phoneResp = apiClient.dispatch(
                    "EARSIV_PORTAL_TELEFONNO_SORGULA", "RG_BASITTASLAKLAR", token, Collections.emptyMap());
            Object data = phoneResp.get("data");
            if (data instanceof Map) {
                Object tel = ((Map<String, Object>) data).get("telefon");
                if (tel != null) {
                    phone = tel.toString();
                }
            }
            if (phone == null || phone.isBlank()) {
                throw new EarsivApiException("Telefon numarası alınamadı", phoneResp);
            }
        }

        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("CEPTEL", phone);
        jp.put("KCEPTEL", false);
        jp.put("TIP", "");

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_SMSSIFRE_GONDER", "RG_SMSONAY", token, jp);

        Object data = response.get("data");
        if (!(data instanceof Map) || ((Map<String, Object>) data).get("oid") == null) {
            throw new EarsivApiException("SMS gönderilemedi", response);
        }
        return new SmsInitResponse(((Map<String, Object>) data).get("oid").toString());
    }

    /**
     * SMS kodunu doğrular. PHP'deki obfuscated komut ("0lhozfib5410mp") birebir korunur.
     */
    @SuppressWarnings("unchecked")
    public boolean verifySmsCode(String token, String code, String operationId, List<Map<String, Object>> invoices) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("SIFRE", code);
        jp.put("OID", operationId);
        jp.put("OPR", 1);
        jp.put("DATA", invoices != null ? invoices : new ArrayList<>());

        Map<String, Object> response = apiClient.dispatch(
                "0lhozfib5410mp", "RG_SMSONAY", token, jp);

        Object data = response.get("data");
        if (!(data instanceof Map)) {
            return false;
        }
        Object sonuc = ((Map<String, Object>) data).get("sonuc");
        if (sonuc == null) {
            return false;
        }
        return !"0".equals(sonuc.toString());
    }
}
