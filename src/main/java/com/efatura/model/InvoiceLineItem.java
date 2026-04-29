package com.efatura.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Tek bir fatura kalemini (mal/hizmet satırı) temsil eder.
 * GIB API'sinde <code>malHizmetTable</code> dizisinin bir elemanı olarak gönderilir.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceLineItem {

    /** Mal/hizmet adı — malHizmet */
    private String productName;

    /** Miktar — miktar */
    private BigDecimal quantity;

    /** Birim (UnitType değeri, örn. "C62") — birim */
    private String unit;

    /** Birim fiyat — birimFiyat */
    private String unitPrice;

    /** Satır toplam fiyat (miktar x birimFiyat) — fiyat */
    private String price;

    /** İskonto artışı — iskontoArttm */
    private String discountIncrease;

    /** İskonto oranı (%) — iskontoOrani */
    private BigDecimal discountRate;

    /** İskonto tutarı — iskontoTutari */
    private String discountAmount;

    /** İskonto nedeni — iskontoNedeni */
    private String discountReason;

    /** Mal/hizmet tutarı (iskonto sonrası) — malHizmetTutari */
    private String totalAmount;

    /** KDV oranı (%) — kdvOrani */
    private BigDecimal vatRate;

    /** KDV tutarı — kdvTutari */
    private String vatAmount;

    /** Verginin KDV tutarı — vergininKdvTutari */
    private String taxVatAmount;
}
