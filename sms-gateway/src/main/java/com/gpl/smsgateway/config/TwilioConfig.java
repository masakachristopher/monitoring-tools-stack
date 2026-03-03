package com.gpl.smsgateway.config;

import com.twilio.Twilio;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
@Getter
public class TwilioConfig {

    @Value("${twilio.enabled:false}")
    private boolean enabled;

    @Value("${twilio.account-sid:placeholder}")
    private String accountSid;

    @Value("${twilio.auth-token:placeholder}")
    private String authToken;

    @PostConstruct
    public void initTwilio() {
        if (!enabled) {
            log.info("Twilio is DISABLED.");
            return;
        }
        Twilio.init(accountSid, authToken);
        log.info("Twilio initialized for SMS gateway.");
    }
}
