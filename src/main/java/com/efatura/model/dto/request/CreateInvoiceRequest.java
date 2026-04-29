package com.efatura.model.dto.request;

import com.efatura.model.InvoiceLineItem;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateInvoiceRequest {

    private String uuid;
    private String documentNumber;

    @NotBlank(message = "Fatura tarihi boş olamaz")
    private String date;

    private String time;
    private String currency;
    private String currencyRate;

    @NotBlank(message = "Fatura tipi boş olamaz")
    private String invoiceType;

    private String whichType;
    private String taxOrIdentityNumber;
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
    private List<Object> refundTable;
    private String specialBaseAmount;
    private String specialBasePercent;
    private String specialBaseTaxAmount;
    private String taxType;
    private List<InvoiceLineItem> itemOrServiceList;
    private String type;
    private String base;
    private String itemOrServiceTotalPrice;
    private String totalDiscount;
    private String calculatedVAT;
    private String taxTotalPrice;
    private String includedTaxesTotalPrice;
    private String paymentPrice;
    private String note;
    private String orderNumber;
    private String orderData;
    private String waybillNumber;
    private String waybillDate;
    private String receiptNumber;
    private String voucherDate;
    private String voucherTime;
    private String voucherType;
    private String zReportNumber;
    private String okcSerialNumber;
}
