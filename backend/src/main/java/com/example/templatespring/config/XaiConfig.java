package com.example.templatespring.config;

import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties(XaiProperties.class)
public class XaiConfig {

    private static final long TIMEOUT_PADRAO_MS = 10_000L;
    private static final long LEITURA_PADRAO_MS = 60_000L;

    @Bean
    public RestTemplate xaiRestTemplate(XaiProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(timeoutValido(properties.connectTimeoutMs(), TIMEOUT_PADRAO_MS)));
        factory.setReadTimeout(Duration.ofMillis(timeoutValido(properties.readTimeoutMs(), LEITURA_PADRAO_MS)));
        return new RestTemplate(factory);
    }

    private long timeoutValido(Long valor, long padrao) {
        return valor == null || valor <= 0 ? padrao : valor;
    }
}
