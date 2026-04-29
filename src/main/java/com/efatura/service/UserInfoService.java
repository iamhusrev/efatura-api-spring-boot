package com.efatura.service;

import com.efatura.exception.EarsivApiException;
import com.efatura.exception.NullDataException;
import com.efatura.mapper.UserInfoMapper;
import com.efatura.model.UserInformation;
import com.efatura.model.dto.response.UserInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

/**
 * Kullanıcı bilgilerini getirme/güncelleme servisi.
 * PHP getUserInformationsData() ve sendUserInformationsData() karşılığı.
 */
@Service
@RequiredArgsConstructor
public class UserInfoService {

    private final EarsivApiClient apiClient;
    private final UserInfoMapper userInfoMapper;

    @SuppressWarnings("unchecked")
    public UserInformation getUserInfo(String token) {
        Map<String, Object> response = apiClient.dispatch(
                "EARSIV_PORTAL_KULLANICI_BILGILERI_GETIR", "RG_KULLANICI", token, Collections.emptyMap());

        Object data = response.get("data");
        if (!(data instanceof Map)) {
            throw new EarsivApiException("Kullanıcı bilgisi beklenen formatta değil", response);
        }
        return userInfoMapper.fromApiMap((Map<String, Object>) data);
    }

    public UserInfoResponse getUserInfoResponse(String token) {
        return userInfoMapper.toResponse(getUserInfo(token));
    }

    public void saveUserInfo(String token, UserInformation userInfo) {
        if (userInfo == null) {
            throw new NullDataException("Kullanıcı bilgisi boş olamaz");
        }
        Map<String, Object> jp = userInfoMapper.toApiMap(userInfo);
        apiClient.dispatch(
                "EARSIV_PORTAL_KULLANICI_BILGILERI_KAYDET", "RG_KULLANICI", token, jp);
    }
}
