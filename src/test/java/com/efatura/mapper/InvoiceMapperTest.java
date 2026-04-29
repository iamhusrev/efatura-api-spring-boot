package com.efatura.mapper;

import com.efatura.model.Invoice;
import com.efatura.model.InvoiceLineItem;
import com.efatura.model.InvoiceSummary;
import com.efatura.model.dto.request.CreateInvoiceRequest;
import com.efatura.model.enums.CurrencyType;
import com.efatura.model.enums.InvoiceType;
import com.efatura.model.enums.UnitType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceMapperTest {

    private InvoiceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new InvoiceMapper();
    }

    @Test
    void toTurkishApiMap_shouldProduceExpectedTurkishKeys() {
        Invoice invoice = Invoice.builder()
                .uuid("550e8400-e29b-41d4-a716-446655440000")
                .date("09/02/2026")
                .time("10:30:00")
                .currency(CurrencyType.TURK_LIRASI.getValue())
                .invoiceType(InvoiceType.SATIS.getValue())
                .invoiceAcceptorTitle("ACME Ltd")
                .city("İstanbul")
                .build();

        Map<String, Object> map = mapper.toTurkishApiMap(invoice);

        assertEquals("550e8400-e29b-41d4-a716-446655440000", map.get("faturaUuid"));
        assertEquals("09/02/2026", map.get("faturaTarihi"));
        assertEquals("10:30:00", map.get("saat"));
        assertEquals("TRY", map.get("paraBirimi"));
        assertEquals("SATIS", map.get("faturaTipi"));
        assertEquals("ACME Ltd", map.get("aliciUnvan"));
        assertEquals("İstanbul", map.get("sehir"));
        // Default değerler korunmalı
        assertEquals("5000/30000", map.get("hangiTip"));
        assertEquals("11111111111", map.get("vknTckn"));
        assertEquals("İskonto", map.get("tip"));
    }

    @Test
    void turkishApiMap_roundTrip_shouldPreserveAllFields() {
        Invoice original = Invoice.builder()
                .uuid("550e8400-e29b-41d4-a716-446655440000")
                .documentNumber("FTR2026000001")
                .date("09/02/2026")
                .time("10:30:00")
                .currency("TRY")
                .invoiceType("SATIS")
                .invoiceAcceptorTitle("Test Firma")
                .invoiceAcceptorName("Ahmet")
                .invoiceAcceptorLastName("Yılmaz")
                .city("Ankara")
                .country("Türkiye")
                .email("test@example.com")
                .build();

        Map<String, Object> map = mapper.toTurkishApiMap(original);
        Invoice roundTripped = mapper.fromTurkishApiMap(map);

        assertEquals(original.getUuid(), roundTripped.getUuid());
        assertEquals(original.getDocumentNumber(), roundTripped.getDocumentNumber());
        assertEquals(original.getDate(), roundTripped.getDate());
        assertEquals(original.getTime(), roundTripped.getTime());
        assertEquals(original.getCurrency(), roundTripped.getCurrency());
        assertEquals(original.getInvoiceType(), roundTripped.getInvoiceType());
        assertEquals(original.getInvoiceAcceptorTitle(), roundTripped.getInvoiceAcceptorTitle());
        assertEquals(original.getInvoiceAcceptorName(), roundTripped.getInvoiceAcceptorName());
        assertEquals(original.getInvoiceAcceptorLastName(), roundTripped.getInvoiceAcceptorLastName());
        assertEquals(original.getCity(), roundTripped.getCity());
        assertEquals(original.getCountry(), roundTripped.getCountry());
        assertEquals(original.getEmail(), roundTripped.getEmail());
    }

    @Test
    void lineItems_shouldMapWithTurkishKeys() {
        InvoiceLineItem item = InvoiceLineItem.builder()
                .productName("Yazılım Geliştirme")
                .quantity(new BigDecimal("10"))
                .unit(UnitType.GUN.getValue())
                .unitPrice("1000")
                .price("10000")
                .vatRate(new BigDecimal("18"))
                .vatAmount("1800")
                .build();

        Invoice invoice = Invoice.builder()
                .uuid(Invoice.generateUuid())
                .itemOrServiceList(List.of(item))
                .build();

        Map<String, Object> map = mapper.toTurkishApiMap(invoice);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lineItems = (List<Map<String, Object>>) map.get("malHizmetTable");

        assertEquals(1, lineItems.size());
        Map<String, Object> firstLine = lineItems.get(0);
        assertEquals("Yazılım Geliştirme", firstLine.get("malHizmet"));
        assertEquals(new BigDecimal("10"), firstLine.get("miktar"));
        assertEquals("DAY", firstLine.get("birim"));
        assertEquals("1000", firstLine.get("birimFiyat"));
        assertEquals(new BigDecimal("18"), firstLine.get("kdvOrani"));
        assertEquals("1800", firstLine.get("kdvTutari"));
    }

    @Test
    void summaryToTurkishMap_shouldHaveExpectedKeys() {
        InvoiceSummary summary = InvoiceSummary.builder()
                .documentNumber("FTR2026000001")
                .acceptorTaxOrIdentityNumber("11111111111")
                .acceptorTitleNameSurname("Test Firma")
                .documentDate("09/02/2026")
                .uuid("550e8400-e29b-41d4-a716-446655440000")
                .build();

        Map<String, Object> map = mapper.summaryToTurkishMap(summary);

        assertEquals("FTR2026000001", map.get("belgeNumarasi"));
        assertEquals("11111111111", map.get("aliciVknTckn"));
        assertEquals("Test Firma", map.get("aliciUnvanAdSoyad"));
        assertEquals("09/02/2026", map.get("belgeTarihi"));
        assertEquals("FATURA", map.get("belgeTuru"));
        assertEquals("550e8400-e29b-41d4-a716-446655440000", map.get("ettn"));
    }

    @Test
    void fromCreateRequest_shouldApplyDefaultValues() {
        CreateInvoiceRequest req = new CreateInvoiceRequest();
        req.setDate("09/02/2026");
        req.setInvoiceType("SATIS");
        req.setInvoiceAcceptorTitle("Test");

        Invoice invoice = mapper.fromCreateRequest(req);

        assertNotNull(invoice.getUuid());
        assertEquals("5000/30000", invoice.getWhichType());
        assertEquals("11111111111", invoice.getTaxOrIdentityNumber());
        assertEquals("İskonto", invoice.getType());
        assertEquals("0", invoice.getSpecialBaseAmount());
        assertEquals("", invoice.getDocumentNumber());
    }

    @Test
    void fromCreateRequest_shouldPreserveExplicitUuid() {
        CreateInvoiceRequest req = new CreateInvoiceRequest();
        req.setUuid("550e8400-e29b-41d4-a716-446655440000");
        req.setDate("09/02/2026");
        req.setInvoiceType("SATIS");

        Invoice invoice = mapper.fromCreateRequest(req);

        assertEquals("550e8400-e29b-41d4-a716-446655440000", invoice.getUuid());
    }
}
