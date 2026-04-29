package com.efatura.controller;

import com.efatura.model.dto.response.CompanyInfoResponse;
import com.efatura.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
@Tag(name = "Company", description = "Firma/kişi sorgulama")
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/{taxNumber}")
    @Operation(summary = "VKN/TCKN ile firma bilgisi sorgula")
    public ResponseEntity<CompanyInfoResponse> getCompanyInfo(
            @RequestHeader("X-Earsiv-Token") String token,
            @PathVariable String taxNumber) {
        return ResponseEntity.ok(companyService.getCompanyInfo(token, taxNumber));
    }
}
