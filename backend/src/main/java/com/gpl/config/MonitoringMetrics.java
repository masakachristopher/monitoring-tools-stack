package com.gpl.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
public class MonitoringMetrics {

    private final Counter alertsReceivedCounter;
    private final Counter smsAlertsSentCounter;

    public MonitoringMetrics(MeterRegistry registry) {
        this.alertsReceivedCounter = Counter.builder("gpl.alerts.received")
                .description("Total alerts received from Alertmanager")
                .register(registry);

        this.smsAlertsSentCounter = Counter.builder("gpl.alerts.sms.sent")
                .description("Total SMS alerts sent")
                .register(registry);
    }
}
