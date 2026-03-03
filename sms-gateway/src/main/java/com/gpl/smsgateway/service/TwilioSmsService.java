package com.gpl.smsgateway.service;

import com.gpl.smsgateway.config.TwilioConfig;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "eskisms.enabled", havingValue = "false", matchIfMissing = true)
public class TwilioSmsService implements SmsService {

    private final TwilioConfig twilioConfig;
    private final String fromNumber;

    public TwilioSmsService(TwilioConfig twilioConfig,
                            @Value("${twilio.from-number:}") String fromNumber) {
        this.twilioConfig = twilioConfig;
        this.fromNumber = fromNumber;
    }

    @Override
    public String sendSms(String recipient, String message) {
        if (!twilioConfig.isEnabled()) {
            log.info("Twilio disabled — skipping SMS to {}", recipient);
            return null;
        }

        if (fromNumber == null || fromNumber.isBlank()) {
            log.error("Twilio from-number not configured — cannot send SMS");
            return null;
        }

        try {
            Message msg = Message.creator(
                    new PhoneNumber(recipient),
                    new PhoneNumber(fromNumber),
                    message
            ).create();

            log.info("Twilio SMS sent to {} sid={}", recipient, msg.getSid());
            return msg.getSid();
        } catch (Exception e) {
            log.error("Twilio failed to send SMS to {}: {}", recipient, e.getMessage());
            return null;
        }
    }

    @Override
    public boolean isEnabled() {
        return twilioConfig.isEnabled();
    }

    @Override
    public String getProviderName() {
        return "Twilio";
    }
}
