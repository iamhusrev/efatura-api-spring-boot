package com.efatura.service;

import com.efatura.exception.EarsivApiException;
import com.efatura.exception.NullDataException;
import com.efatura.mapper.InvoiceMapper;
import com.efatura.model.Invoice;
import com.efatura.model.InvoiceSummary;
import com.efatura.model.dto.response.InvoiceListResponse;
import com.efatura.model.dto.response.InvoiceResponse;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fatura iş operasyonları — PHP InvoiceManager'ın fatura metodları karşılığı.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private static final String CREATE_SUCCESS_MESSAGE =
            "Faturanız başarıyla oluşturulmuştur. Düzenlenen Belgeler menüsünden faturanıza ulaşabilirsiniz.";
    private static final String CANCEL_SUCCESS_SUBSTRING = " fatura başarıyla silindi.";

    private final EarsivApiClient apiClient;
    private final InvoiceMapper invoiceMapper;

    /**
     * Taslak fatura oluşturur. Başarı mesajı birebir beklenen string ile karşılaştırılır.
     * PHP createDraftBasicInvoice() karşılığı.
     */
    public InvoiceResponse createDraftInvoice(String token, Invoice invoice) {
        if (invoice == null) {
            throw new NullDataException("Fatura bilgisi boş olamaz");
        }
        Map<String, Object> jp = invoiceMapper.toTurkishApiMap(invoice);
        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_FATURA_OLUSTUR", "RG_BASITFATURA", token, jp);

        Object data = response.get("data");
        if (data == null || !CREATE_SUCCESS_MESSAGE.equals(data.toString())) {
            Map<String, Object> errorData = new LinkedHashMap<>();
            errorData.put("data", data);
            throw new EarsivApiException("Fatura oluşturulamadı", errorData);
        }
        return invoiceMapper.toResponse(invoice);
    }

    /**
     * Tarih aralığında kullanıcının kestiği faturaları listeler.
     * status: "hepsi" (default), "onayli" veya "onaysiz".
     * PHP getInvoicesFromAPI() karşılığı + status filter eklendi.
     */
    public InvoiceListResponse getInvoices(String token, String startDate, String endDate, String status) {
        InvoiceListResponse all = fetchAllInvoices(token, startDate, endDate);
        if (status == null || status.isBlank() || "hepsi".equalsIgnoreCase(status)) {
            return all;
        }
        String expected = "onayli".equalsIgnoreCase(status) ? "Onaylandı" : "Onaylanmadı";
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> item : all.getInvoices()) {
            if (expected.equals(String.valueOf(item.get("onayDurumu")))) {
                filtered.add(item);
            }
        }
        return new InvoiceListResponse(filtered.size(), filtered);
    }

    public InvoiceListResponse getInvoices(String token, String startDate, String endDate) {
        return getInvoices(token, startDate, endDate, "hepsi");
    }

    @SuppressWarnings("unchecked")
    private InvoiceListResponse fetchAllInvoices(String token, String startDate, String endDate) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("baslangic", startDate);
        jp.put("bitis", endDate);
        jp.put("hangiTip", "5000/30000");
        jp.put("table", new ArrayList<>());

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_TASLAKLARI_GETIR", "RG_BASITTASLAKLAR", token, jp);

        List<Map<String, Object>> invoices = (List<Map<String, Object>>) response.getOrDefault("data", new ArrayList<>());
        return new InvoiceListResponse(invoices.size(), invoices);
    }

    /**
     * Tarih aralığında kullanıcıya kesilen faturaları listeler.
     * PHP getInvoicesMeFromAPI() karşılığı.
     */
    @SuppressWarnings("unchecked")
    public InvoiceListResponse getInvoicesIssuedToMe(String token, String startDate, String endDate) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("baslangic", startDate);
        jp.put("bitis", endDate);

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_ADIMA_KESILEN_BELGELERI_GETIR", "RG_ALICI_TASLAKLAR", token, jp);

        List<Map<String, Object>> invoices = (List<Map<String, Object>>) response.getOrDefault("data", new ArrayList<>());
        return new InvoiceListResponse(invoices.size(), invoices);
    }

    /**
     * ETTN (UUID) ile tek bir fatura getirir.
     * PHP getInvoiceFromAPI() karşılığı.
     */
    @SuppressWarnings("unchecked")
    public InvoiceResponse getInvoice(String token, String uuid) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("ettn", uuid);

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_FATURA_GETIR", "RG_BASITFATURA", token, jp);

        Object data = response.get("data");
        if (!(data instanceof Map)) {
            throw new EarsivApiException("Fatura verisi beklenen formatta değil", response);
        }
        Invoice invoice = invoiceMapper.fromTurkishApiMap((Map<String, Object>) data);
        return invoiceMapper.toResponse(invoice);
    }

    /**
     * Faturanın HTML çıktısını getirir.
     * PHP getInvoiceHTML() karşılığı.
     */
    public String getInvoiceHtml(String token, String uuid, boolean signed) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("ettn", uuid);
        jp.put("onayDurumu", signed ? "Onaylandı" : "Onaylanmadı");

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_FATURA_GOSTER", "RG_TASLAKLAR", token, jp);

        Object data = response.get("data");
        return data != null ? data.toString() : "";
    }

    /**
     * Faturanın PDF çıktısını üretir. Önce HTML'i alıp openhtmltopdf ile PDF'e çevirir.
     * PHP getInvoicePDF() karşılığı (mPDF yerine openhtmltopdf).
     */
    public byte[] getInvoicePdf(String token, String uuid, boolean signed) {
        String html = getInvoiceHtml(token, uuid, signed);
        String xhtml = toXhtml(html);
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(xhtml, null);
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception e) {
            log.error("PDF üretilemedi: {}", e.getMessage());
            throw new EarsivApiException("PDF üretilemedi: " + e.getMessage(), null);
        }
    }

    /**
     * GIB'in döndürdüğü HTML, openhtmltopdf'e doğrudan verilemiyor çünkü
     * XHTML uyumlu değil (script içinde escape edilmemiş `&`, hatalı body
     * style syntax'ı vs.) ve ana tablo sabit px genişlikte — A4'e (~794 px)
     * sığmadığı için sağ kenar PDF'te kırpılıyor.
     *
     * Çözüm: içeriğe hiç dokunma, sadece sayfa boyutunu HTML'deki gerçek
     * outer table genişliğinden dinamik hesapla + cömert safety margin
     * ekle. Böylece logolar, tablo oranları ve tasarım tamamen orijinal
     * kalır ama sağ kenar hiçbir koşulda kırpılmaz.
     */
    private String toXhtml(String html) {
        Document doc = Jsoup.parse(html);

        int contentWidthPx = detectOuterWidthPx(doc);
        // Sayfa kenar boşlukları: orijinal GIB body style'ı 0.6in (~15mm) yatay,
        // 0.79in (~20mm) dikey istiyor ama syntax bozuk olduğu için browser da
        // uygulamıyor. Biz @page üzerinden makul bir margin veriyoruz; sayfa
        // genişliğini bu margin'i kapsayacak şekilde büyütüyoruz, böylece
        // content dimensions hiç değişmez sadece etrafına padding oluşur.
        int horizMarginMm = 10;
        int vertMarginMm = 10;
        // 1 CSS px @ 96 dpi = 25.4 / 96 ≈ 0.2646 mm. 40 px safety buffer.
        int contentWidthMm = (int) Math.ceil((contentWidthPx + 40) * 0.2646);
        int pageWidthMm = contentWidthMm + 2 * horizMarginMm;
        int pageHeightMm = (int) Math.ceil(pageWidthMm * 1.414);

        String printCss =
                "@page { size: " + pageWidthMm + "mm " + pageHeightMm + "mm; " +
                "margin: " + vertMarginMm + "mm " + horizMarginMm + "mm; }\n" +
                // GIB body'si bozuk `style=margin-left=0.6in;` kullanıyor, reset.
                "html, body { margin: 0 !important; padding: 0 !important; }\n";

        if (doc.head() != null) {
            doc.head().appendElement("style").attr("type", "text/css").text(printCss);
        }

        doc.outputSettings()
                .syntax(Document.OutputSettings.Syntax.xml)
                .escapeMode(Entities.EscapeMode.xhtml)
                .prettyPrint(false);

        log.info("PDF render: content width={}px → page {}x{}mm", contentWidthPx, pageWidthMm, pageHeightMm);
        return doc.html();
    }

    /**
     * Body'nin en dış tablosunun `width` attribute'ını px olarak döner.
     * GIB şablonu genelde 800 kullanıyor; yakalanamazsa güvenli default.
     */
    private int detectOuterWidthPx(Document doc) {
        int defaultPx = 820;
        int maxPx = defaultPx;
        for (Element table : doc.select("body table[width]")) {
            String raw = table.attr("width").trim();
            if (raw.isEmpty() || raw.endsWith("%")) {
                continue;
            }
            try {
                int px = Integer.parseInt(raw.replaceAll("[^0-9]", ""));
                if (px > maxPx) {
                    maxPx = px;
                }
            } catch (NumberFormatException ignored) {
                // ignore
            }
        }
        return maxPx;
    }

    /**
     * Fatura iptal eder. Başarı cevabı ' fatura başarıyla silindi.' alt-metnini içermelidir.
     * PHP cancelInvoice() karşılığı.
     */
    public void cancelInvoice(String token, InvoiceSummary summary, String reason) {
        if (summary == null) {
            throw new NullDataException("Fatura özeti boş olamaz");
        }
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("silinecekler", List.of(invoiceMapper.summaryToTurkishMap(summary)));
        jp.put("aciklama", reason != null && !reason.isBlank() ? reason : "Yanlış İşlem");

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_FATURA_SIL", "RG_BASITTASLAKLAR", token, jp);

        Object data = response.get("data");
        if (data == null || !data.toString().contains(CANCEL_SUCCESS_SUBSTRING)) {
            throw new EarsivApiException("Fatura iptal edilemedi", response);
        }
    }

    /**
     * Fatura iptal işlemi için yalnızca UUID ve ettn'den minimum özet oluşturur.
     * İptal için daha doğru sonuç için önce getInvoice() ile tam bilgiyi çekip
     * Invoice.toSummary() kullanmak önerilir.
     */
    public InvoiceSummary buildMinimalSummary(String uuid) {
        return InvoiceSummary.builder().uuid(uuid).documentType("FATURA").build();
    }

    /**
     * İndirme URL'ini döner. HTTP çağrısı yapılmaz.
     * PHP getDownloadURL() karşılığı.
     */
    public String buildDownloadUrl(String token, String uuid, boolean signed) {
        return apiClient.buildDownloadUrl(token, uuid, signed);
    }

    /**
     * Tarih aralığında belirli ETTN listesine göre onaylanmamış faturaları getirir.
     * PHP getEttnInvoiceFromAPIArray() karşılığı.
     */
    @SuppressWarnings("unchecked")
    public InvoiceListResponse getInvoicesByEttn(String token, String startDate, String endDate, List<String> ettnList) {
        Map<String, Object> jp = new LinkedHashMap<>();
        jp.put("baslangic", startDate);
        jp.put("bitis", endDate);
        jp.put("hangiTip", "5000/30000");
        jp.put("table", new ArrayList<>());

        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_TASLAKLARI_GETIR", "RG_BASITTASLAKLAR", token, jp);

        List<Map<String, Object>> all = (List<Map<String, Object>>) response.getOrDefault("data", new ArrayList<>());
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> item : all) {
            Object onay = item.get("onayDurumu");
            Object ettn = item.get("ettn");
            if ("Onaylanmadı".equals(String.valueOf(onay)) && ettn != null && ettnList.contains(ettn.toString())) {
                filtered.add(item);
            }
        }
        return new InvoiceListResponse(filtered.size(), filtered);
    }
}
