package com.efatura.service;

import com.efatura.model.dto.response.CompanyInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * VKN/TCKN ile firma bilgisi sorgulama.
 * PHP getCompanyInfo() karşılığı.
 */
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final EarsivApiClient apiClient;

    @SuppressWarnings("unchecked")
    public CompanyInfoResponse getCompanyInfo(String token, String taxNumber) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("vknTcknn", taxNumber);

        Map<String, Object> response = apiClient.dispatch(
                "SICIL_VEYA_MERNISTEN_BILGILERI_GETIR", "RG_BASITFATURA", token, jp);

        Object data = response.get("data");
        Map<String, Object> dataMap = data instanceof Map ? (Map<String, Object>) data : new LinkedHashMap<>();
        return new CompanyInfoResponse(taxNumber, dataMap);
    }
}
