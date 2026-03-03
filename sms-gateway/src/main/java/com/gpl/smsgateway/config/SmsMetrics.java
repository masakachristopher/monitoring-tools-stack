package com.gpl.smsgateway.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
public class SmsMetrics {

    private final Counter smsSuccessCounter;
    private final Counter smsFailureCounter;
    private final Counter smsSkippedCounter;
    private final Counter alertsReceivedCounter;

    public SmsMetrics(MeterRegistry registry) {
        this.smsSuccessCounter = Counter.builder("gpl.sms.sent")
                .tag("result", "success")
                .description("SMS messages sent successfully")
                .register(registry);

        this.smsFailureCounter = Counter.builder("gpl.sms.sent")
                .tag("result", "failure")
                .description("SMS messages that failed to send")
                .register(registry);

        this.smsSkippedCounter = Counter.builder("gpl.sms.sent")
                .tag("result", "skipped")
                .description("SMS messages skipped (disabled or no recipients)")
                .register(registry);

        this.alertsReceivedCounter = Counter.builder("gpl.sms.alerts.received")
                .description("Total alert webhooks received from Alertmanager")
                .register(registry);
    }
}
