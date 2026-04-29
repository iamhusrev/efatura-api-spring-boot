package com.efatura.mapper;

import com.efatura.model.UserInformation;
import com.efatura.model.dto.request.UserInfoUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UserInfoMapperTest {

    private UserInfoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UserInfoMapper();
    }

    @Test
    void roundTrip_shouldPreserveFields() {
        UserInformation original = UserInformation.builder()
                .vknTckn("12345678901")
                .unvan("Test Firma")
                .il("İstanbul")
                .telNo("02121234567")
                .ePostaAdresi("info@example.com")
                .build();

        Map<String, Object> map = mapper.toApiMap(original);
        UserInformation result = mapper.fromApiMap(map);

        assertEquals(original.getVknTckn(), result.getVknTckn());
        assertEquals(original.getUnvan(), result.getUnvan());
        assertEquals(original.getIl(), result.getIl());
        assertEquals(original.getTelNo(), result.getTelNo());
        assertEquals(original.getEPostaAdresi(), result.getEPostaAdresi());
    }

    @Test
    void mergeUpdate_shouldPreserveVknTcknFromCurrent() {
        UserInformation current = UserInformation.builder()
                .vknTckn("12345678901")
                .unvan("Eski Unvan")
                .build();

        UserInfoUpdateRequest req = new UserInfoUpdateRequest();
        req.setUnvan("Yeni Unvan");
        req.setIl("Ankara");

        UserInformation merged = mapper.mergeUpdate(current, req);

        // vknTckn güncellenmemeli
        assertEquals("12345678901", merged.getVknTckn());
        // Yeni değerler uygulanmalı
        assertEquals("Yeni Unvan", merged.getUnvan());
        assertEquals("Ankara", merged.getIl());
    }
}
