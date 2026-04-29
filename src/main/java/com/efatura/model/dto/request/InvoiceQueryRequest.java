package com.efatura.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InvoiceQueryRequest {

    /** dd/MM/yyyy formatında */
    @NotBlank(message = "Başlangıç tarihi boş olamaz")
    private String startDate;

    /** dd/MM/yyyy formatında */
    @NotBlank(message = "Bitiş tarihi boş olamaz")
    private String endDate;
}
