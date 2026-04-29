package com.efatura.model.dto.request;

import lombok.Data;

@Data
public class CancelInvoiceRequest {

    private String reason;

    public String getReasonOrDefault() {
        return reason == null || reason.isBlank() ? "Yanlış İşlem" : reason;
    }
}
