package com.efatura.mapper;

import com.efatura.model.UserInformation;
import com.efatura.model.dto.request.UserInfoUpdateRequest;
import com.efatura.model.dto.response.UserInfoResponse;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * UserInformation için dönüşüm sınıfı.
 * Alan isimleri zaten Türkçe olduğu için çoğu dönüşüm birebir kopyadır.
 */
@Component
public class UserInfoMapper {

    public UserInformation fromApiMap(Map<String, Object> data) {
        if (data == null) {
            return UserInformation.builder().build();
        }
        return UserInformation.builder()
                .vknTckn(asString(data.get("vknTckn")))
                .unvan(asString(data.get("unvan")))
                .ad(asString(data.get("ad")))
                .soyad(asString(data.get("soyad")))
                .sicilNo(asString(data.get("sicilNo")))
                .mersisNo(asString(data.get("mersisNo")))
                .vergiDairesi(asString(data.get("vergiDairesi")))
                .cadde(asString(data.get("cadde")))
                .apartmanAdi(asString(data.get("apartmanAdi")))
                .apartmanNo(asString(data.get("apartmanNo")))
                .kapiNo(asString(data.get("kapiNo")))
                .kasaba(asString(data.get("kasaba")))
                .ilce(asString(data.get("ilce")))
                .il(asString(data.get("il")))
                .postaKodu(asString(data.get("postaKodu")))
                .ulke(asString(data.get("ulke")))
                .telNo(asString(data.get("telNo")))
                .faksNo(asString(data.get("faksNo")))
                .ePostaAdresi(asString(data.get("ePostaAdresi")))
                .webSitesiAdresi(asString(data.get("webSitesiAdresi")))
                .isMerkezi(asString(data.get("isMerkezi")))
                .build();
    }

    public Map<String, Object> toApiMap(UserInformation info) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("vknTckn", info.getVknTckn());
        map.put("unvan", info.getUnvan());
        map.put("ad", info.getAd());
        map.put("soyad", info.getSoyad());
        map.put("sicilNo", info.getSicilNo());
        map.put("mersisNo", info.getMersisNo());
        map.put("vergiDairesi", info.getVergiDairesi());
        map.put("cadde", info.getCadde());
        map.put("apartmanAdi", info.getApartmanAdi());
        map.put("apartmanNo", info.getApartmanNo());
        map.put("kapiNo", info.getKapiNo());
        map.put("kasaba", info.getKasaba());
        map.put("ilce", info.getIlce());
        map.put("il", info.getIl());
        map.put("postaKodu", info.getPostaKodu());
        map.put("ulke", info.getUlke());
        map.put("telNo", info.getTelNo());
        map.put("faksNo", info.getFaksNo());
        map.put("ePostaAdresi", info.getEPostaAdresi());
        map.put("webSitesiAdresi", info.getWebSitesiAdresi());
        map.put("isMerkezi", info.getIsMerkezi());
        return map;
    }

    public UserInfoResponse toResponse(UserInformation info) {
        return new UserInfoResponse(
                info.getVknTckn(),
                info.getUnvan(),
                info.getAd(),
                info.getSoyad(),
                info.getSicilNo(),
                info.getMersisNo(),
                info.getVergiDairesi(),
                info.getCadde(),
                info.getApartmanAdi(),
                info.getApartmanNo(),
                info.getKapiNo(),
                info.getKasaba(),
                info.getIlce(),
                info.getIl(),
                info.getPostaKodu(),
                info.getUlke(),
                info.getTelNo(),
                info.getFaksNo(),
                info.getEPostaAdresi(),
                info.getWebSitesiAdresi(),
                info.getIsMerkezi()
        );
    }

    /**
     * Mevcut UserInformation'ı request ile günceller. vknTckn salt-okunur
     * olduğundan request'ten güncellenmez; mevcut değer korunur.
     */
    public UserInformation mergeUpdate(UserInformation current, UserInfoUpdateRequest req) {
        return UserInformation.builder()
                .vknTckn(current != null ? current.getVknTckn() : null)
                .unvan(req.getUnvan())
                .ad(req.getAd())
                .soyad(req.getSoyad())
                .sicilNo(req.getSicilNo())
                .mersisNo(req.getMersisNo())
                .vergiDairesi(req.getVergiDairesi())
                .cadde(req.getCadde())
                .apartmanAdi(req.getApartmanAdi())
                .apartmanNo(req.getApartmanNo())
                .kapiNo(req.getKapiNo())
                .kasaba(req.getKasaba())
                .ilce(req.getIlce())
                .il(req.getIl())
                .postaKodu(req.getPostaKodu())
                .ulke(req.getUlke())
                .telNo(req.getTelNo())
                .faksNo(req.getFaksNo())
                .ePostaAdresi(req.getEPostaAdresi())
                .webSitesiAdresi(req.getWebSitesiAdresi())
                .isMerkezi(req.getIsMerkezi())
                .build();
    }

    private String asString(Object value) {
        return value == null ? null : value.toString();
    }
}
