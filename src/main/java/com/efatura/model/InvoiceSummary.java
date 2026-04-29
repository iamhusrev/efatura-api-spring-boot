package com.efatura.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fatura iptal/silme işlemlerinde kullanılan özet fatura bilgisi.
 * GIB API'sine gönderilirken Türkçe key'lere çevrilir.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceSummary {

    /** belgeNumarasi */
    private String documentNumber;

    /** aliciVknTckn */
    private String acceptorTaxOrIdentityNumber;

    /** aliciUnvanAdSoyad */
    private String acceptorTitleNameSurname;

    /** belgeTarihi */
    private String documentDate;

    /** belgeTuru — her zaman "FATURA" */
    @Builder.Default
    private String documentType = "FATURA";

    /** ettn — fatura UUID */
    private String uuid;
}
