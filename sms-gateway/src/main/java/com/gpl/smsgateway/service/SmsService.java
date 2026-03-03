package com.gpl.smsgateway.service;

public interface SmsService {

    String sendSms(String recipient, String message);

    boolean isEnabled();

    String getProviderName();
}
