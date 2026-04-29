package com.efatura.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "earsiv")
public class EarsivApiProperties {

    private String baseUrl;
    private String dispatchPath;
    private String tokenPath;
    private String esignPath;
    private String downloadPath;
    private String referrerPath;
    private String loginCommand;

    public String getReferrerUrl() {
        return baseUrl + referrerPath;
    }

    public String getDispatchUrl() {
        return baseUrl + dispatchPath;
    }

    public String getTokenUrl() {
        return baseUrl + tokenPath;
    }

    public String getEsignUrl() {
        return baseUrl + esignPath;
    }

    public String getDownloadUrl() {
        return baseUrl + downloadPath;
    }
}
