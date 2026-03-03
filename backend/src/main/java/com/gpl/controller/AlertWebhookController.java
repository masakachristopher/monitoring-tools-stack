package com.gpl.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Receives Alertmanager webhook payloads and logs them.
 * SMS alerting is handled by the independent sms-gateway container.
 */
@RestController
@RequestMapping("/api/internal/alerts")
@Slf4j
public class AlertWebhookController {

    @PostMapping
    public ResponseEntity<String> handleAlert(@RequestBody Map<String, Object> payload) {
        String status = (String) payload.getOrDefault("status", "unknown");
        List<Map<String, Object>> alerts = (List<Map<String, Object>>) payload.getOrDefault("alerts", List.of());

        for (Map<String, Object> alert : alerts) {
            Map<String, String> labels = (Map<String, String>) alert.getOrDefault("labels", Map.of());
            Map<String, String> annotations = (Map<String, String>) alert.getOrDefault("annotations", Map.of());

            log.info("[ALERT] status={} severity={} alertname={} summary={}",
                    alert.getOrDefault("status", status),
                    labels.getOrDefault("severity", "unknown"),
                    labels.getOrDefault("alertname", "unknown"),
                    annotations.getOrDefault("summary", ""));
        }

        return ResponseEntity.ok("received");
    }
}
