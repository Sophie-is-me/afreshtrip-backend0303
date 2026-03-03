package org.zou.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Data
@Component
@ConfigurationProperties(prefix = "alipay")
public class AliPayConfig {
    private String appId;
    private String privateKey;
    private String alipayPublicKey;
    private String notifyUrl;
    private String returnUrl;
    private String gatewayUrl;

    @PostConstruct
    public void validateConfiguration() {
        if (!StringUtils.hasText(appId)) {
            throw new IllegalArgumentException("Alipay configuration error: appId is required");
        }
        if (!StringUtils.hasText(privateKey)) {
            throw new IllegalArgumentException("Alipay configuration error: appPrivateKey is required");
        }
        if (!StringUtils.hasText(alipayPublicKey)) {
            throw new IllegalArgumentException("Alipay configuration error: alipayPublicKey is required");
        }
        if (!StringUtils.hasText(notifyUrl)) {
            throw new IllegalArgumentException("Alipay configuration error: notifyUrl is required");
        }
        if (!StringUtils.hasText(returnUrl)) {
            throw new IllegalArgumentException("Alipay configuration error: returnUrl is required");
        }
        if (!StringUtils.hasText(gatewayUrl)) {
            throw new IllegalArgumentException("Alipay configuration error: gateway is required");
        }

        // Validate URLs
        try {
            new java.net.URL(notifyUrl);
            new java.net.URL(returnUrl);
            new java.net.URL(gatewayUrl);
        } catch (java.net.MalformedURLException e) {
            throw new IllegalArgumentException("Alipay configuration error: invalid URL format - " + e.getMessage());
        }
    }
}
