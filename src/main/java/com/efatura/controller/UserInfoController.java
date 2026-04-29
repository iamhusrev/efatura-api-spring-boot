package com.efatura.controller;

import com.efatura.mapper.UserInfoMapper;
import com.efatura.model.UserInformation;
import com.efatura.model.dto.request.UserInfoUpdateRequest;
import com.efatura.model.dto.response.UserInfoResponse;
import com.efatura.service.UserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-info")
@RequiredArgsConstructor
@Tag(name = "User Info", description = "Kullanıcı/firma bilgileri")
public class UserInfoController {

    private final UserInfoService userInfoService;
    private final UserInfoMapper userInfoMapper;

    @GetMapping
    @Operation(summary = "Kullanıcı bilgilerini getir")
    public ResponseEntity<UserInfoResponse> getUserInfo(@RequestHeader("X-Earsiv-Token") String token) {
        return ResponseEntity.ok(userInfoService.getUserInfoResponse(token));
    }

    @PutMapping
    @Operation(summary = "Kullanıcı bilgilerini güncelle (vknTckn salt-okunur)")
    public ResponseEntity<UserInfoResponse> updateUserInfo(
            @RequestHeader("X-Earsiv-Token") String token,
            @Valid @RequestBody UserInfoUpdateRequest request) {
        UserInformation current = userInfoService.getUserInfo(token);
        UserInformation merged = userInfoMapper.mergeUpdate(current, request);
        userInfoService.saveUserInfo(token, merged);
        return ResponseEntity.ok(userInfoMapper.toResponse(merged));
    }
}
