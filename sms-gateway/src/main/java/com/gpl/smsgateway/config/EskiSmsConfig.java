package com.gpl.smsgateway.config;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
@Slf4j
@Getter
public class EskiSmsConfig {

    @Value("${eskisms.enabled:false}")
    private boolean enabled;

    @Value("${eskisms.api-token:}")
    private String apiToken;

    @Value("${eskisms.sender-id:GPL}")
    private String senderId;

    @Value("${eskisms.base-url:https://eskisms.com/api/http/sms/send}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        if (enabled) {
            log.info("EskiSMS is ENABLED. Sender ID: {}, API URL: {}", senderId, baseUrl);
        } else {
            log.info("EskiSMS is DISABLED.");
        }
    }
}
