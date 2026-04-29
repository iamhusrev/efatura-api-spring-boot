package com.efatura.mapper;

import com.efatura.model.Invoice;
import com.efatura.model.InvoiceLineItem;
import com.efatura.model.InvoiceSummary;
import com.efatura.model.dto.request.CreateInvoiceRequest;
import com.efatura.model.dto.response.InvoiceResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Invoice modelini GIB API'sinin beklediği Türkçe key'li Map yapısına ve tersine dönüştürür.
 * PHP'deki Invoice::export() / mapWithTurkishKeys() karşılığı.
 */
@Component
public class InvoiceMapper {

    /**
     * Invoice modelini GIB API'sine gönderilecek Türkçe key'li map'e dönüştürür.
     * PHP Invoice::export() ile birebir aynı key setini üretir.
     */
    public Map<String, Object> toTurkishApiMap(Invoice invoice) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("faturaUuid", invoice.getUuid());
        map.put("belgeNumarasi", invoice.getDocumentNumber());
        map.put("faturaTarihi", invoice.getDate());
        map.put("saat", invoice.getTime());
        map.put("paraBirimi", invoice.getCurrency());
        map.put("dovzTLkur", invoice.getCurrencyRate());
        map.put("faturaTipi", invoice.getInvoiceType());
        map.put("hangiTip", invoice.getWhichType());
        map.put("vknTckn", invoice.getTaxOrIdentityNumber());
        map.put("aliciUnvan", invoice.getInvoiceAcceptorTitle());
        map.put("aliciAdi", invoice.getInvoiceAcceptorName());
        map.put("aliciSoyadi", invoice.getInvoiceAcceptorLastName());
        map.put("binaAdi", invoice.getBuildingName());
        map.put("binaNo", invoice.getBuildingNumber());
        map.put("kapiNo", invoice.getDoorNumber());
        map.put("kasabaKoy", invoice.getTown());
        map.put("vergiDairesi", invoice.getTaxAdministration());
        map.put("ulke", invoice.getCountry());
        map.put("bulvarcaddesokak", invoice.getAvenueStreet());
        map.put("mahalleSemtIlce", invoice.getDistrict());
        map.put("sehir", invoice.getCity());
        map.put("postaKodu", invoice.getPostNumber());
        map.put("tel", invoice.getTelephoneNumber());
        map.put("fax", invoice.getFaxNumber());
        map.put("eposta", invoice.getEmail());
        map.put("websitesi", invoice.getWebsite());
        map.put("iadeTable", invoice.getRefundTable() != null ? invoice.getRefundTable() : new ArrayList<>());
        map.put("ozelMatrahTutari", invoice.getSpecialBaseAmount());
        map.put("ozelMatrahOrani", invoice.getSpecialBasePercent());
        map.put("ozelMatrahVergiTutari", invoice.getSpecialBaseTaxAmount());
        map.put("vergiCesidi", invoice.getTaxType());
        map.put("malHizmetTable", lineItemsToTurkishList(invoice.getItemOrServiceList()));
        map.put("tip", invoice.getType());
        map.put("matrah", invoice.getBase());
        map.put("malhizmetToplamTutari", invoice.getItemOrServiceTotalPrice());
        map.put("toplamIskonto", invoice.getTotalDiscount());
        map.put("hesaplanankdv", invoice.getCalculatedVAT());
        map.put("vergilerToplami", invoice.getTaxTotalPrice());
        map.put("vergilerDahilToplamTutar", invoice.getIncludedTaxesTotalPrice());
        map.put("odenecekTutar", invoice.getPaymentPrice());
        map.put("not", invoice.getNote());
        map.put("siparisNumarasi", invoice.getOrderNumber());
        map.put("siparisTarihi", invoice.getOrderData());
        map.put("irsaliyeNumarasi", invoice.getWaybillNumber());
        map.put("irsaliyeTarihi", invoice.getWaybillDate());
        map.put("fisNo", invoice.getReceiptNumber());
        map.put("fisTarihi", invoice.getVoucherDate());
        map.put("fisSaati", invoice.getVoucherTime());
        map.put("fisTipi", invoice.getVoucherType());
        map.put("zRaporNo", invoice.getZReportNumber());
        map.put("okcSeriNo", invoice.getOkcSerialNumber());
        return map;
    }

    /**
     * GIB API'sinden gelen Türkçe key'li map'i Invoice modeline çevirir.
     * PHP Invoice::mapWithTurkishKeys() karşılığı.
     */
    @SuppressWarnings("unchecked")
    public Invoice fromTurkishApiMap(Map<String, Object> data) {
        if (data == null) {
            return Invoice.builder().uuid(Invoice.generateUuid()).build();
        }
        return Invoice.builder()
                .uuid(asString(data.get("faturaUuid"), Invoice.generateUuid()))
                .documentNumber(asString(data.get("belgeNumarasi"), ""))
                .date(asString(data.get("faturaTarihi"), ""))
                .time(asString(data.get("saat"), ""))
                .currency(asString(data.get("paraBirimi"), ""))
                .currencyRate(asString(data.get("dovzTLkur"), ""))
                .invoiceType(asString(data.get("faturaTipi"), ""))
                .whichType(asString(data.get("hangiTip"), "5000/30000"))
                .taxOrIdentityNumber(asString(data.get("vknTckn"), "11111111111"))
                .invoiceAcceptorTitle(asString(data.get("aliciUnvan"), ""))
                .invoiceAcceptorName(asString(data.get("aliciAdi"), ""))
                .invoiceAcceptorLastName(asString(data.get("aliciSoyadi"), ""))
                .buildingName(asString(data.get("binaAdi"), ""))
                .buildingNumber(asString(data.get("binaNo"), ""))
                .doorNumber(asString(data.get("kapiNo"), ""))
                .town(asString(data.get("kasabaKoy"), ""))
                .taxAdministration(asString(data.get("vergiDairesi"), ""))
                .country(asString(data.get("ulke"), ""))
                .avenueStreet(asString(data.get("bulvarcaddesokak"), ""))
                .district(asString(data.get("mahalleSemtIlce"), ""))
                .city(asString(data.get("sehir"), ""))
                .postNumber(asString(data.get("postaKodu"), ""))
                .telephoneNumber(asString(data.get("tel"), ""))
                .faxNumber(asString(data.get("fax"), ""))
                .email(asString(data.get("eposta"), ""))
                .website(asString(data.get("websitesi"), ""))
                .refundTable(data.get("iadeTable") instanceof List ? (List<Object>) data.get("iadeTable") : new ArrayList<>())
                .specialBaseAmount(asString(data.get("ozelMatrahTutari"), "0"))
                .specialBasePercent(asString(data.get("ozelMatrahOrani"), "0"))
                .specialBaseTaxAmount(asString(data.get("ozelMatrahVergiTutari"), "0"))
                .taxType(asString(data.get("vergiCesidi"), ""))
                .itemOrServiceList(lineItemsFromTurkishList(data.get("malHizmetTable")))
                .type(asString(data.get("tip"), "İskonto"))
                .base(asString(data.get("matrah"), ""))
                .itemOrServiceTotalPrice(asString(data.get("malhizmetToplamTutari"), ""))
                .totalDiscount(asString(data.get("toplamIskonto"), ""))
                .calculatedVAT(asString(data.get("hesaplanankdv"), ""))
                .taxTotalPrice(asString(data.get("vergilerToplami"), ""))
                .includedTaxesTotalPrice(asString(data.get("vergilerDahilToplamTutar"), ""))
                .paymentPrice(asString(data.get("odenecekTutar"), ""))
                .note(asString(data.get("not"), ""))
                .orderNumber(asString(data.get("siparisNumarasi"), ""))
                .orderData(asString(data.get("siparisTarihi"), ""))
                .waybillNumber(asString(data.get("irsaliyeNumarasi"), ""))
                .waybillDate(asString(data.get("irsaliyeTarihi"), ""))
                .receiptNumber(asString(data.get("fisNo"), ""))
                .voucherDate(asString(data.get("fisTarihi"), ""))
                .voucherTime(asString(data.get("fisSaati"), ""))
                .voucherType(asString(data.get("fisTipi"), ""))
                .zReportNumber(asString(data.get("zRaporNo"), ""))
                .okcSerialNumber(asString(data.get("okcSeriNo"), ""))
                .build();
    }

    /**
     * REST API'den gelen CreateInvoiceRequest'i Invoice modeline çevirir.
     * UUID yoksa yeni bir tane üretir.
     */
    public Invoice fromCreateRequest(CreateInvoiceRequest req) {
        return Invoice.builder()
                .uuid(req.getUuid() != null ? req.getUuid() : Invoice.generateUuid())
                .documentNumber(defaultIfNull(req.getDocumentNumber(), ""))
                .date(req.getDate())
                .time(req.getTime())
                .currency(req.getCurrency())
                .currencyRate(req.getCurrencyRate())
                .invoiceType(req.getInvoiceType())
                .whichType(defaultIfNull(req.getWhichType(), "5000/30000"))
                .taxOrIdentityNumber(defaultIfNull(req.getTaxOrIdentityNumber(), "11111111111"))
                .invoiceAcceptorTitle(req.getInvoiceAcceptorTitle())
                .invoiceAcceptorName(req.getInvoiceAcceptorName())
                .invoiceAcceptorLastName(req.getInvoiceAcceptorLastName())
                .buildingName(req.getBuildingName())
                .buildingNumber(req.getBuildingNumber())
                .doorNumber(req.getDoorNumber())
                .town(req.getTown())
                .taxAdministration(req.getTaxAdministration())
                .country(req.getCountry())
                .avenueStreet(req.getAvenueStreet())
                .district(req.getDistrict())
                .city(req.getCity())
                .postNumber(req.getPostNumber())
                .telephoneNumber(req.getTelephoneNumber())
                .faxNumber(req.getFaxNumber())
                .email(req.getEmail())
                .website(req.getWebsite())
                .refundTable(req.getRefundTable() != null ? req.getRefundTable() : new ArrayList<>())
                .specialBaseAmount(defaultIfNull(req.getSpecialBaseAmount(), "0"))
                .specialBasePercent(defaultIfNull(req.getSpecialBasePercent(), "0"))
                .specialBaseTaxAmount(defaultIfNull(req.getSpecialBaseTaxAmount(), "0"))
                .taxType(req.getTaxType())
                .itemOrServiceList(req.getItemOrServiceList() != null ? req.getItemOrServiceList() : new ArrayList<>())
                .type(defaultIfNull(req.getType(), "İskonto"))
                .base(req.getBase())
                .itemOrServiceTotalPrice(req.getItemOrServiceTotalPrice())
                .totalDiscount(req.getTotalDiscount())
                .calculatedVAT(req.getCalculatedVAT())
                .taxTotalPrice(req.getTaxTotalPrice())
                .includedTaxesTotalPrice(req.getIncludedTaxesTotalPrice())
                .paymentPrice(req.getPaymentPrice())
                .note(req.getNote())
                .orderNumber(defaultIfNull(req.getOrderNumber(), ""))
                .orderData(defaultIfNull(req.getOrderData(), ""))
                .waybillNumber(defaultIfNull(req.getWaybillNumber(), ""))
                .waybillDate(defaultIfNull(req.getWaybillDate(), ""))
                .receiptNumber(defaultIfNull(req.getReceiptNumber(), ""))
                .voucherDate(defaultIfNull(req.getVoucherDate(), ""))
                .voucherTime(defaultIfNull(req.getVoucherTime(), ""))
                .voucherType(defaultIfNull(req.getVoucherType(), ""))
                .zReportNumber(defaultIfNull(req.getZReportNumber(), ""))
                .okcSerialNumber(defaultIfNull(req.getOkcSerialNumber(), ""))
                .build();
    }

    /** Invoice modelini REST cevap DTO'suna çevirir. */
    public InvoiceResponse toResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .uuid(invoice.getUuid())
                .documentNumber(invoice.getDocumentNumber())
                .date(invoice.getDate())
                .time(invoice.getTime())
                .currency(invoice.getCurrency())
                .currencyRate(invoice.getCurrencyRate())
                .invoiceType(invoice.getInvoiceType())
                .whichType(invoice.getWhichType())
                .taxOrIdentityNumber(invoice.getTaxOrIdentityNumber())
                .invoiceAcceptorTitle(invoice.getInvoiceAcceptorTitle())
                .invoiceAcceptorName(invoice.getInvoiceAcceptorName())
                .invoiceAcceptorLastName(invoice.getInvoiceAcceptorLastName())
                .buildingName(invoice.getBuildingName())
                .buildingNumber(invoice.getBuildingNumber())
                .doorNumber(invoice.getDoorNumber())
                .town(invoice.getTown())
                .taxAdministration(invoice.getTaxAdministration())
                .country(invoice.getCountry())
                .avenueStreet(invoice.getAvenueStreet())
                .district(invoice.getDistrict())
                .city(invoice.getCity())
                .postNumber(invoice.getPostNumber())
                .telephoneNumber(invoice.getTelephoneNumber())
                .faxNumber(invoice.getFaxNumber())
                .email(invoice.getEmail())
                .website(invoice.getWebsite())
                .refundTable(invoice.getRefundTable())
                .specialBaseAmount(invoice.getSpecialBaseAmount())
                .specialBasePercent(invoice.getSpecialBasePercent())
                .specialBaseTaxAmount(invoice.getSpecialBaseTaxAmount())
                .taxType(invoice.getTaxType())
                .itemOrServiceList(invoice.getItemOrServiceList())
                .type(invoice.getType())
                .base(invoice.getBase())
                .itemOrServiceTotalPrice(invoice.getItemOrServiceTotalPrice())
                .totalDiscount(invoice.getTotalDiscount())
                .calculatedVAT(invoice.getCalculatedVAT())
                .taxTotalPrice(invoice.getTaxTotalPrice())
                .includedTaxesTotalPrice(invoice.getIncludedTaxesTotalPrice())
                .paymentPrice(invoice.getPaymentPrice())
                .note(invoice.getNote())
                .orderNumber(invoice.getOrderNumber())
                .orderData(invoice.getOrderData())
                .waybillNumber(invoice.getWaybillNumber())
                .waybillDate(invoice.getWaybillDate())
                .receiptNumber(invoice.getReceiptNumber())
                .voucherDate(invoice.getVoucherDate())
                .voucherTime(invoice.getVoucherTime())
                .voucherType(invoice.getVoucherType())
                .zReportNumber(invoice.getZReportNumber())
                .okcSerialNumber(invoice.getOkcSerialNumber())
                .build();
    }

    /**
     * InvoiceSummary'yi GIB API'sinin beklediği Türkçe key'li map'e çevirir.
     * PHP Invoice::getSummary() karşılığı.
     */
    public Map<String, Object> summaryToTurkishMap(InvoiceSummary summary) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("belgeNumarasi", summary.getDocumentNumber());
        map.put("aliciVknTckn", summary.getAcceptorTaxOrIdentityNumber());
        map.put("aliciUnvanAdSoyad", summary.getAcceptorTitleNameSurname());
        map.put("belgeTarihi", summary.getDocumentDate());
        map.put("belgeTuru", summary.getDocumentType() != null ? summary.getDocumentType() : "FATURA");
        map.put("ettn", summary.getUuid());
        return map;
    }

    // ========== Line Item Mapping ==========

    private List<Map<String, Object>> lineItemsToTurkishList(List<InvoiceLineItem> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> list = new ArrayList<>(items.size());
        for (InvoiceLineItem item : items) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("malHizmet", item.getProductName());
            m.put("miktar", item.getQuantity());
            m.put("birim", item.getUnit());
            m.put("birimFiyat", item.getUnitPrice());
            m.put("fiyat", item.getPrice());
            m.put("iskontoArttm", item.getDiscountIncrease());
            m.put("iskontoOrani", item.getDiscountRate());
            m.put("iskontoTutari", item.getDiscountAmount());
            m.put("iskontoNedeni", item.getDiscountReason());
            m.put("malHizmetTutari", item.getTotalAmount());
            m.put("kdvOrani", item.getVatRate());
            m.put("kdvTutari", item.getVatAmount());
            m.put("vergininKdvTutari", item.getTaxVatAmount());
            list.add(m);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private List<InvoiceLineItem> lineItemsFromTurkishList(Object raw) {
        if (!(raw instanceof List<?> rawList)) {
            return new ArrayList<>();
        }
        List<InvoiceLineItem> result = new ArrayList<>(rawList.size());
        for (Object o : rawList) {
            if (o instanceof Map) {
                Map<String, Object> m = (Map<String, Object>) o;
                result.add(InvoiceLineItem.builder()
                        .productName(asString(m.get("malHizmet"), null))
                        .quantity(asBigDecimal(m.get("miktar")))
                        .unit(asString(m.get("birim"), null))
                        .unitPrice(asString(m.get("birimFiyat"), null))
                        .price(asString(m.get("fiyat"), null))
                        .discountIncrease(asString(m.get("iskontoArttm"), null))
                        .discountRate(asBigDecimal(m.get("iskontoOrani")))
                        .discountAmount(asString(m.get("iskontoTutari"), null))
                        .discountReason(asString(m.get("iskontoNedeni"), null))
                        .totalAmount(asString(m.get("malHizmetTutari"), null))
                        .vatRate(asBigDecimal(m.get("kdvOrani")))
                        .vatAmount(asString(m.get("kdvTutari"), null))
                        .taxVatAmount(asString(m.get("vergininKdvTutari"), null))
                        .build());
            }
        }
        return result;
    }

    // ========== Helpers ==========

    private String asString(Object value, String defaultValue) {
        return value == null ? defaultValue : value.toString();
    }

    private BigDecimal asBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String defaultIfNull(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }
}
