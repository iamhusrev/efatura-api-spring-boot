package com.efatura.controller;

import com.efatura.mapper.InvoiceMapper;
import com.efatura.model.Invoice;
import com.efatura.model.dto.request.CancelInvoiceRequest;
import com.efatura.model.dto.request.CreateInvoiceRequest;
import com.efatura.model.dto.response.DownloadUrlResponse;
import com.efatura.model.dto.response.InvoiceListResponse;
import com.efatura.model.dto.response.InvoiceResponse;
import com.efatura.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Fatura işlemleri")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceMapper invoiceMapper;

    /**
     * Taslak fatura oluşturur. GIB eArşiv akışında tüm faturalar önce
     * "Onaylanmadı" (taslak) statüsünde doğar; `/api/sms/send` → `/api/sms/verify`
     * ile onaylanırsa "Onaylandı" statüsüne geçer.
     */
    @PostMapping
    @Operation(summary = "Taslak fatura oluştur (sonra SMS ile onaylanabilir)")
    public ResponseEntity<InvoiceResponse> createInvoice(
            @RequestHeader("X-Earsiv-Token") String token,
            @Valid @RequestBody CreateInvoiceRequest request) {
        Invoice invoice = invoiceMapper.fromCreateRequest(request);
        return ResponseEntity.ok(invoiceService.createDraftInvoice(token, invoice));
    }

    /**
     * Tarih aralığındaki faturaları listeler. Status filtresi:
     * "hepsi" (default), "onayli" veya "onaysiz".
     */
    @GetMapping
    @Operation(summary = "Tarih aralığında kullanıcının kestiği faturaları listele")
    public ResponseEntity<InvoiceListResponse> listInvoices(
            @RequestHeader("X-Earsiv-Token") String token,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "hepsi") String status) {
        return ResponseEntity.ok(invoiceService.getInvoices(token, startDate, endDate, status));
    }

    @GetMapping("/issued-to-me")
    @Operation(summary = "Tarih aralığında kullanıcıya kesilen faturaları listele")
    public ResponseEntity<InvoiceListResponse> listInvoicesIssuedToMe(
            @RequestHeader("X-Earsiv-Token") String token,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(invoiceService.getInvoicesIssuedToMe(token, startDate, endDate));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "UUID ile tek fatura getir")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @RequestHeader("X-Earsiv-Token") String token,
            @PathVariable String uuid) {
        return ResponseEntity.ok(invoiceService.getInvoice(token, uuid));
    }

    @GetMapping(value = "/{uuid}/html", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Fatura HTML çıktısı")
    public ResponseEntity<String> getInvoiceHtml(
            @RequestHeader("X-Earsiv-Token") String token,
            @PathVariable String uuid,
            @RequestParam(defaultValue = "true") boolean signed) {
        return ResponseEntity.ok(invoiceService.getInvoiceHtml(token, uuid, signed));
    }

    @GetMapping(value = "/{uuid}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Fatura PDF çıktısı")
    public ResponseEntity<byte[]> getInvoicePdf(
            @RequestHeader("X-Earsiv-Token") String token,
            @PathVariable String uuid,
            @RequestParam(defaultValue = "true") boolean signed) {
        byte[] pdf = invoiceService.getInvoicePdf(token, uuid, signed);
        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"fatura-" + uuid + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/{uuid}/download-url")
    @Operation(summary = "Fatura indirme URL'i")
    public ResponseEntity<DownloadUrlResponse> getDownloadUrl(
            @RequestHeader("X-Earsiv-Token") String token,
            @PathVariable String uuid,
            @RequestParam(defaultValue = "true") boolean signed) {
        String url = invoiceService.buildDownloadUrl(token, uuid, signed);
        return ResponseEntity.ok(new DownloadUrlResponse(url));
    }

    @DeleteMapping("/{uuid}")
    @Operation(summary = "Fatura iptal et")
    public ResponseEntity<Void> cancelInvoice(
            @RequestHeader("X-Earsiv-Token") String token,
            @PathVariable String uuid,
            @RequestBody(required = false) CancelInvoiceRequest request) {
        // Önce tam fatura bilgisini al (iptal için ayrıntılı özet gerekli)
        InvoiceResponse full = invoiceService.getInvoice(token, uuid);
        Invoice invoice = Invoice.builder()
                .uuid(full.getUuid())
                .documentNumber(full.getDocumentNumber())
                .taxOrIdentityNumber(full.getTaxOrIdentityNumber())
                .invoiceAcceptorTitle(full.getInvoiceAcceptorTitle())
                .date(full.getDate())
                .build();
        String reason = request != null ? request.getReasonOrDefault() : "Yanlış İşlem";
        invoiceService.cancelInvoice(token, invoice.toSummary(), reason);
        return ResponseEntity.noContent().build();
    }
}
