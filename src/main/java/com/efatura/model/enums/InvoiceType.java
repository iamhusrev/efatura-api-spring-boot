package com.efatura.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InvoiceType {

    SATIS("SATIS"),
    IADE("IADE"),
    TEVKIFAT("TEVKIFAT"),
    ISTISNA("ISTISNA"),
    OZEL_MATRAH("OZELMATRAH"),
    IHRAC_KAYITLI("IHRACKAYITLI"),
    HAL_TIPI_FATURA_SATIS("HKSSATIS"),
    HAL_TIPI_FATURA_KOMISYONCU("HKSKOMISYONCU");

    @JsonValue
    private final String value;
}
