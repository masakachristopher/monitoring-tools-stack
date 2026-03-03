package com.gpl.smsgateway.controller;

import com.gpl.smsgateway.config.SmsMetrics;
import com.gpl.smsgateway.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sms")
@RequiredArgsConstructor
@Slf4j
public class AlertSmsController {

    private final SmsService smsService;
    private final SmsMetrics metrics;

    @Value("${app.alerts.sms-recipients:}")
    private String smsRecipients;

    @Value("${app.alerts.enabled:true}")
    private boolean alertsEnabled;

    @PostMapping("/alert")
    public ResponseEntity<Map<String, String>> handleSmsAlert(@RequestBody Map<String, Object> payload) {
        metrics.getAlertsReceivedCounter().increment();

        if (!alertsEnabled || !smsService.isEnabled()) {
            log.warn("SMS alerts skipped: alerts.enabled={}, sms.enabled={} ({})",
                    alertsEnabled, smsService.isEnabled(), smsService.getProviderName());
            metrics.getSmsSkippedCounter().increment();
            return ResponseEntity.ok(Map.of("status", "skipped"));
        }

        if (smsRecipients == null || smsRecipients.isBlank()) {
            log.warn("SMS alerts skipped: no recipients configured");
            metrics.getSmsSkippedCounter().increment();
            return ResponseEntity.ok(Map.of("status", "no-recipients"));
        }

        String status = (String) payload.getOrDefault("status", "unknown");
        List<Map<String, Object>> alerts = (List<Map<String, Object>>) payload.getOrDefault("alerts", List.of());

        int sent = 0;
        for (Map<String, Object> alert : alerts) {
            String alertStatus = (String) alert.getOrDefault("status", status);
            Map<String, String> labels = (Map<String, String>) alert.getOrDefault("labels", Map.of());
            Map<String, String> annotations = (Map<String, String>) alert.getOrDefault("annotations", Map.of());

            String alertName = labels.getOrDefault("alertname", "Unknown");
            String severity = labels.getOrDefault("severity", "unknown");
            String summary = annotations.getOrDefault("summary", "No summary");
            String description = annotations.getOrDefault("description", "");

            String smsBody = String.format(
                    "%s - %s (%s)\n%s\n%s",
                    alertStatus.toUpperCase(),
                    alertName,
                    severity.toUpperCase(),
                    summary,
                    description
            ).trim();

            if (smsBody.length() > 320) {
                smsBody = smsBody.substring(0, 317) + "...";
            }

            sent += sendSmsToRecipients(smsBody);

            log.info("[SMS ALERT] status={} alert={} severity={} provider={} recipients={}",
                    alertStatus, alertName, severity, smsService.getProviderName(), smsRecipients);
        }

        return ResponseEntity.ok(Map.of("status", "sent", "count", String.valueOf(sent)));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "smsProvider", smsService.getProviderName(),
                "smsEnabled", String.valueOf(smsService.isEnabled())
        ));
    }

    private int sendSmsToRecipients(String body) {
        int count = 0;
        String[] recipients = smsRecipients.split(",");
        for (String recipient : recipients) {
            String phone = recipient.trim();
            if (phone.isEmpty()) continue;

            String result = smsService.sendSms(phone, body);
            if (result != null) {
                log.info("Alert SMS sent to {} via {} ref={}", phone, smsService.getProviderName(), result);
                metrics.getSmsSuccessCounter().increment();
                count++;
            } else {
                log.error("Failed to send alert SMS to {} via {}", phone, smsService.getProviderName());
                metrics.getSmsFailureCounter().increment();
            }
        }
        return count;
    }
}
