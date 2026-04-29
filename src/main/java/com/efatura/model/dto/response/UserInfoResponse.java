package com.efatura.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {

    private String vknTckn;
    private String unvan;
    private String ad;
    private String soyad;
    private String sicilNo;
    private String mersisNo;
    private String vergiDairesi;
    private String cadde;
    private String apartmanAdi;
    private String apartmanNo;
    private String kapiNo;
    private String kasaba;
    private String ilce;
    private String il;
    private String postaKodu;
    private String ulke;
    private String telNo;
    private String faksNo;
    private String ePostaAdresi;
    private String webSitesiAdresi;
    private String isMerkezi;
}
