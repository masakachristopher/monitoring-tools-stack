package com.gpl.smsgateway.service;

import com.gpl.smsgateway.config.EskiSmsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "eskisms.enabled", havingValue = "true")
public class EskiSmsService implements SmsService {

    private final EskiSmsConfig config;
    private final RestTemplate restTemplate;

    @Override
    public String sendSms(String recipient, String message) {
        if (!config.isEnabled()) {
            log.info("EskiSMS disabled — skipping SMS to {}", recipient);
            return null;
        }

        String normalizedRecipient = recipient.startsWith("+")
                ? recipient.substring(1) : recipient;

        Map<String, String> body = Map.of(
                "api_token", config.getApiToken(),
                "recipient", normalizedRecipient,
                "sender_id", config.getSenderId(),
                "type", "plain",
                "message", message
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", "application/json");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    config.getBaseUrl(), request, Map.class);

            log.info("EskiSMS response for {}: status={}, body={}",
                    normalizedRecipient, response.getStatusCode(), response.getBody());

            if (response.getBody() != null) {
                return String.valueOf(response.getBody().getOrDefault("message_id", "sent"));
            }
            return "sent";
        } catch (Exception e) {
            log.error("EskiSMS failed to send to {}: {}", normalizedRecipient, e.getMessage());
            return null;
        }
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }

    @Override
    public String getProviderName() {
        return "EskiSMS";
    }
}
