package com.efatura.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SmsVerifyRequest {

    @NotBlank(message = "SMS kodu boş olamaz")
    private String code;

    @NotBlank(message = "Operasyon ID boş olamaz")
    private String operationId;

    /** Doğrulanacak fatura özetleri */
    private List<Map<String, Object>> invoices;
}
