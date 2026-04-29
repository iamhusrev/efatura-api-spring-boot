package com.efatura.config;

import com.fasterxml.jackson.databind.MapperFeature;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Standart JavaBeans decapitalize kuralı `getEPostaAdresi` gibi getter'ları
 * `EPostaAdresi` property'sine eşliyor ve JSON'a büyük harfle çıkarıyor.
 * USE_STD_BEAN_NAMING bu davranışı düzelterek property'yi `ePostaAdresi` yapar.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder.featuresToEnable(MapperFeature.USE_STD_BEAN_NAMING);
    }
}
