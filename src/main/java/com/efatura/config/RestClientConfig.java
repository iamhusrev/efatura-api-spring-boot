package com.efatura.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(EarsivApiProperties properties) {
        return RestClient.builder()
                .defaultHeader("accept", "*/*")
                .defaultHeader("accept-language", "tr,en-US;q=0.9,en;q=0.8")
                .defaultHeader("cache-control", "no-cache")
                .defaultHeader("pragma", "no-cache")
                .defaultHeader("sec-fetch-mode", "cors")
                .defaultHeader("sec-fetch-site", "same-origin")
                .defaultHeader("User-Agent",
                        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_14_6) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/87.0.4280.67 Safari/537.36")
                .defaultHeader("Origin", properties.getBaseUrl())
                .defaultHeader("Referer", properties.getReferrerUrl())
                .build();
    }
}
