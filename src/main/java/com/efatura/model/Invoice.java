package com.efatura.model;

import com.efatura.exception.InvalidUuidException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fatura modeli — İngilizce alan isimleri kullanılır.
 * GIB API'sine giderken {@code com.efatura.mapper.InvoiceMapper} tarafından
 * Türkçe key'lere çevrilir. Toplam 47 alan + kalem listesi.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    private String uuid;

    @Builder.Default
    private String documentNumber = "";

    private String date;
    private String time;
    private String currency;
    private String currencyRate;
    private String invoiceType;

    @Builder.Default
    private String whichType = "5000/30000";

    @Builder.Default
    private String taxOrIdentityNumber = "11111111111";

    private String invoiceAcceptorTitle;
    private String invoiceAcceptorName;
    private String invoiceAcceptorLastName;
    private String buildingName;
    private String buildingNumber;
    private String doorNumber;
    private String town;
    private String taxAdministration;
    private String country;
    private String avenueStreet;
    private String district;
    private String city;
    private String postNumber;
    private String telephoneNumber;
    private String faxNumber;
    private String email;
    private String website;

    @Builder.Default
    private List<Object> refundTable = new ArrayList<>();

    @Builder.Default
    private String specialBaseAmount = "0";

    @Builder.Default
    private String specialBasePercent = "0";

    @Builder.Default
    private String specialBaseTaxAmount = "0";

    private String taxType;

    @Builder.Default
    private List<InvoiceLineItem> itemOrServiceList = new ArrayList<>();

    @Builder.Default
    private String type = "İskonto";

    private String base;
    private String itemOrServiceTotalPrice;
    private String totalDiscount;
    private String calculatedVAT;
    private String taxTotalPrice;
    private String includedTaxesTotalPrice;
    private String paymentPrice;
    private String note;

    @Builder.Default
    private String orderNumber = "";

    @Builder.Default
    private String orderData = "";

    @Builder.Default
    private String waybillNumber = "";

    @Builder.Default
    private String waybillDate = "";

    @Builder.Default
    private String receiptNumber = "";

    @Builder.Default
    private String voucherDate = "";

    @Builder.Default
    private String voucherTime = "";

    @Builder.Default
    private String voucherType = "";

    @Builder.Default
    private String zReportNumber = "";

    @Builder.Default
    private String okcSerialNumber = "";

    /**
     * UUID yoksa yeni bir UUID üretir. PHP'deki Ramsey::uuid1() davranışını
     * Java'daki {@link UUID#randomUUID()} ile karşılar (v4).
     */
    public static String generateUuid() {
        return UUID.randomUUID().toString();
    }

    /**
     * Fatura özetini iptal/silme işlemleri için üretir.
     * PHP'deki Invoice::getSummary() karşılığı.
     */
    public InvoiceSummary toSummary() {
        return InvoiceSummary.builder()
                .documentNumber(documentNumber)
                .acceptorTaxOrIdentityNumber(taxOrIdentityNumber)
                .acceptorTitleNameSurname(invoiceAcceptorTitle)
                .documentDate(date)
                .documentType("FATURA")
                .uuid(uuid)
                .build();
    }

    /**
     * UUID değerini doğrular ve atar. Geçersizse {@link InvalidUuidException} fırlatır.
     */
    public void setUuidValidated(String uuid) {
        try {
            UUID.fromString(uuid);
        } catch (IllegalArgumentException e) {
            throw new InvalidUuidException("UUID Hatalı: " + uuid);
        }
        this.uuid = uuid;
    }
}
