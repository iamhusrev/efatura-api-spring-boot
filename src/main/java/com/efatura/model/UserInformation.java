package com.efatura.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Kullanıcı/firma bilgileri modeli.
 * Alan isimleri zaten Türkçe — GIB API'si ile birebir uyumlu.
 * PHP'deki {@code UserInformations} sınıfının karşılığı.
 * <p>
 * Not: {@code vknTckn} alanı salt-okunur olmalıdır (kullanıcı değiştiremez).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInformation {

    /** Vergi kimlik numarası / TC kimlik (salt-okunur) */
    private String vknTckn;

    /** Unvan */
    private String unvan;

    /** Ad */
    private String ad;

    /** Soyad */
    private String soyad;

    /** Sicil numarası */
    private String sicilNo;

    /** MERSIS numarası */
    private String mersisNo;

    /** Vergi dairesi */
    private String vergiDairesi;

    /** Cadde/Sokak */
    private String cadde;

    /** Apartman adı */
    private String apartmanAdi;

    /** Apartman numarası */
    private String apartmanNo;

    /** Kapı numarası */
    private String kapiNo;

    /** Kasaba */
    private String kasaba;

    /** İlçe */
    private String ilce;

    /** İl */
    private String il;

    /** Posta kodu */
    private String postaKodu;

    /** Ülke */
    private String ulke;

    /** Telefon numarası */
    private String telNo;

    /** Faks numarası */
    private String faksNo;

    /** E-posta adresi */
    private String ePostaAdresi;

    /** Web sitesi adresi */
    private String webSitesiAdresi;

    /** İş merkezi */
    private String isMerkezi;
}
