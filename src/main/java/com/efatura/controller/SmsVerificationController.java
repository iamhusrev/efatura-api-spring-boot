package com.efatura.controller;

import com.efatura.model.dto.request.SmsVerifyRequest;
import com.efatura.model.dto.response.SmsInitResponse;
import com.efatura.service.SmsVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sms")
@RequiredArgsConstructor
@Tag(name = "SMS Verification", description = "SMS doğrulama işlemleri")
public class SmsVerificationController {

    private final SmsVerificationService smsService;

    @PostMapping("/send")
    @Operation(summary = "SMS doğrulama başlat — oid döner")
    public ResponseEntity<SmsInitResponse> sendSms(
            @RequestHeader("X-Earsiv-Token") String token,
            @RequestParam(required = false) String phone) {
        return ResponseEntity.ok(smsService.initializeAndSendSms(token, phone));
    }

    @PostMapping("/verify")
    @Operation(summary = "SMS kodunu doğrula")
    public ResponseEntity<Map<String, Boolean>> verifySms(
            @RequestHeader("X-Earsiv-Token") String token,
            @Valid @RequestBody SmsVerifyRequest request) {
        boolean result = smsService.verifySmsCode(
                token, request.getCode(), request.getOperationId(), request.getInvoices());
        return ResponseEntity.ok(Map.of("success", result));
    }
}
