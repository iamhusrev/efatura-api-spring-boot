package com.efatura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.efatura.config.EarsivApiProperties;

@SpringBootApplication
@EnableConfigurationProperties(EarsivApiProperties.class)
public class EfaturaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EfaturaApplication.class, args);
    }
}
