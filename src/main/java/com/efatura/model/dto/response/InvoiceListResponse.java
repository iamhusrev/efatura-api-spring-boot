package com.efatura.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Fatura listesi cevabı — GIB API'sinden gelen ham veriyi ({@code Map<String, Object>})
 * istemciye olduğu gibi iletir. Liste öğelerinin şeması GIB tarafından belirlenir.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceListResponse {

    private int count;
    private List<Map<String, Object>> invoices;
}
