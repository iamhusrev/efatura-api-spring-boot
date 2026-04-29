# Sorumluluk Reddi Beyanı

Bu belge, **eFatura API** projesinin kullanımına dair hukuki sorumluluk reddini içerir.
Projeyi kullanarak aşağıdaki şartları kabul etmiş sayılırsınız.

---

## 1. Resmi Bir Ürün Değildir

Bu proje **bağımsız ve gönüllü bir açık kaynak çalışmasıdır.**

- **T.C. Gelir İdaresi Başkanlığı (GİB)** tarafından geliştirilmemiştir, desteklenmemektedir ve onaylanmamıştır.
- **Hazine ve Maliye Bakanlığı** ile hiçbir resmi ilişkisi yoktur.
- GİB'in resmi eArşiv portalının (`earsivportal.efatura.gov.tr`) veya test ortamının (`earsivportaltest.efatura.gov.tr`) **herkese açık arayüzleriyle** HTTP üzerinden iletişim kurar; tersine mühendislik veya güvenlik açığı sömürüsü içermez.
- GİB, bu uçları/formatları önceden haber vermeden değiştirebilir. Böyle bir durumda projenin çalışmaması **doğaldır ve yazarın sorumluluğunda değildir.**

## 2. Hiçbir Garanti Verilmez

Yazılım **"OLDUĞU GİBİ" (AS IS)** sunulmaktadır. Yazar(lar) ve katkı verenler:

- Yazılımın **hatasız, kesintisiz veya amaca uygun** çalışacağına dair hiçbir açık veya zımni **garanti vermez**.
- **Ticari elverişlilik**, **belirli bir amaca uygunluk**, **doğruluk** veya **ihlal etmeme** garantilerini reddeder.
- Üretilen çıktıların (fatura, PDF, XML vs.) GİB kurallarına veya yürürlükteki mevzuata **her zaman uyacağını garanti etmez.**

## 3. Vergi ve Mali Sonuçların Tamamı Kullanıcıya Aittir

Bu yazılımla oluşturulan, iptal edilen, sorgulanan veya dönüştürülen her türlü **fatura, belge ve veri** üzerindeki mali, hukuki ve cezai sorumluluk **tamamen kullanıcıya aittir.**

Kullanıcı aşağıdakileri açıkça kabul eder:

- Fatura içeriklerinin doğruluğunu, tutarlılığını ve mevzuata uygunluğunu **kendisi denetleyecektir.**
- Üretim (prod) ortamında kullanmadan önce **yetkili bir mali müşavir (SMMM) veya yeminli mali müşavire (YMM) danışacaktır.**
- KDV, ÖTV, stopaj, damga vergisi vb. hesaplamalardaki hataların sonuçları **kendisine aittir.**
- eArşiv mevzuatı (Vergi Usul Kanunu 433 Sıra No'lu GT, 509 Sıra No'lu GT vs.) gereği saklama, ibraz ve raporlama yükümlülükleri **kendisine aittir.**

## 4. Sorumluluk Sınırlaması

Yazar, aşağıdaki kalemler dahil ancak bunlarla sınırlı olmamak üzere **hiçbir doğrudan veya dolaylı zarardan sorumlu tutulamaz:**

- Yanlış, eksik veya hatalı fatura kesilmesi sonucu oluşan vergi cezaları,
- GİB portalıyla iletişim kopukluğu, token/oturum hataları, veri kaybı,
- Üretim ortamında taslak yerine canlı fatura kesilmesi,
- Yazılımın üçüncü taraflarca kötüye kullanılması,
- Bağımlılıklardaki (Spring Boot, PDFBox, jsoup vb.) güvenlik açıkları,
- Gelir kaybı, itibar kaybı veya sair dolaylı/arızi zararlar.

Tüm bu risklerin bilincinde olarak yazılımı kullanma kararı **tamamen kullanıcıya aittir.**

## 5. Kişisel Veri ve Gizlilik

- Proje hiçbir kullanıcı verisini toplamaz, sunucuya göndermez veya kaydetmez.
- Kullanıcının VKN/TCKN, şifre ve GİB token'ı **yalnızca kullanıcının kendi sunucusunda** işlenir.
- Üretim kullanımında **kimlik bilgilerinin güvenli saklanması** (ör. environment variable, secret manager) kullanıcının sorumluluğundadır.
- Loglama ayarları yapılırken **hassas veri sızıntısına** (token, şifre) karşı önlem almak kullanıcının sorumluluğundadır.

## 6. Geçerli Hukuk

Bu beyan ve ilişkili MIT lisansı kapsamında doğabilecek uyuşmazlıklarda **Türkiye Cumhuriyeti hukuku** geçerlidir.

---

**Özet:** Bu proje *olduğu gibi, garanti olmaksızın* sunulmaktadır. Kullanımdan doğacak her türlü sonuç kullanıcıya aittir. Kabul etmiyorsanız yazılımı kullanmayın.

Lisans detayları için [`LICENSE`](./LICENSE) dosyasına bakınız.
