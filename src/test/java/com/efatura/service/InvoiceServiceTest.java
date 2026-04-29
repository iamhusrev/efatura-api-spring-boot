package com.efatura.service;

import com.efatura.exception.EarsivApiException;
import com.efatura.exception.NullDataException;
import com.efatura.mapper.InvoiceMapper;
import com.efatura.model.Invoice;
import com.efatura.model.InvoiceSummary;
import com.efatura.model.dto.response.InvoiceListResponse;
import com.efatura.model.dto.response.InvoiceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private EarsivApiClient apiClient;

    private InvoiceService invoiceService;
    private InvoiceMapper invoiceMapper;

    @BeforeEach
    void setUp() {
        invoiceMapper = new InvoiceMapper();
        invoiceService = new InvoiceService(apiClient, invoiceMapper);
    }

    @Test
    void createDraftInvoice_shouldReturnResponseOnSuccess() {
        Invoice invoice = Invoice.builder()
                .uuid(Invoice.generateUuid())
                .date("09/02/2026")
                .invoiceType("SATIS")
                .build();

        when(apiClient.dispatch(eq("EARSIV_PORTAL_FATURA_OLUSTUR"), eq("RG_BASITFATURA"), anyString(), any()))
                .thenReturn(Map.of("data",
                        "Faturanız başarıyla oluşturulmuştur. Düzenlenen Belgeler menüsünden faturanıza ulaşabilirsiniz."));

        InvoiceResponse response = invoiceService.createDraftInvoice("token123", invoice);

        assertNotNull(response);
        assertEquals(invoice.getUuid(), response.getUuid());
    }

    @Test
    void createDraftInvoice_shouldThrowOnUnexpectedMessage() {
        Invoice invoice = Invoice.builder().uuid(Invoice.generateUuid()).date("09/02/2026").build();

        when(apiClient.dispatch(anyString(), anyString(), anyString(), any()))
                .thenReturn(Map.of("data", "Beklenmeyen hata mesajı"));

        assertThrows(EarsivApiException.class,
                () -> invoiceService.createDraftInvoice("token", invoice));
    }

    @Test
    void createDraftInvoice_shouldThrowOnNullInvoice() {
        assertThrows(NullDataException.class,
                () -> invoiceService.createDraftInvoice("token", null));
    }

    @Test
    void getInvoices_shouldReturnListResponse() {
        List<Map<String, Object>> fakeInvoices = List.of(
                Map.of("ettn", "uuid-1", "belgeNumarasi", "INV-001"),
                Map.of("ettn", "uuid-2", "belgeNumarasi", "INV-002")
        );
        when(apiClient.dispatch(eq("EARSIV_PORTAL_TASLAKLARI_GETIR"), anyString(), anyString(), any()))
                .thenReturn(Map.of("data", fakeInvoices));

        InvoiceListResponse response = invoiceService.getInvoices("token", "01/01/2026", "31/12/2026");

        assertEquals(2, response.getCount());
        assertEquals(2, response.getInvoices().size());
    }

    @Test
    void cancelInvoice_shouldThrowOnFailureMessage() {
        InvoiceSummary summary = InvoiceSummary.builder()
                .uuid("550e8400-e29b-41d4-a716-446655440000")
                .documentNumber("INV-001")
                .build();

        when(apiClient.dispatch(eq("EARSIV_PORTAL_FATURA_SIL"), anyString(), anyString(), any()))
                .thenReturn(Map.of("data", "İşlem gerçekleşemedi"));

        assertThrows(EarsivApiException.class,
                () -> invoiceService.cancelInvoice("token", summary, "Yanlış İşlem"));
    }

    @Test
    void cancelInvoice_shouldSucceedOnExpectedMessage() {
        InvoiceSummary summary = InvoiceSummary.builder()
                .uuid("550e8400-e29b-41d4-a716-446655440000")
                .build();

        when(apiClient.dispatch(anyString(), anyString(), anyString(), any()))
                .thenReturn(Map.of("data", "1 fatura başarıyla silindi."));

        assertDoesNotThrow(() -> invoiceService.cancelInvoice("token", summary, "Yanlış İşlem"));
    }

    @Test
    void buildDownloadUrl_shouldDelegateToApiClient() {
        when(apiClient.buildDownloadUrl("t", "u", true)).thenReturn("https://example.com/download");

        String url = invoiceService.buildDownloadUrl("t", "u", true);

        assertEquals("https://example.com/download", url);
        verify(apiClient).buildDownloadUrl("t", "u", true);
    }
}
