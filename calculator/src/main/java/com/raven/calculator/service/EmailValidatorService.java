package com.raven.calculator.service;

import com.raven.calculator.feign.EmailValidatorClient;
import com.raven.calculator.model.EmailValidationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

@Service
public class EmailValidatorService {
    @Value("${email.api-key}")
    private String access_key;

    private final EmailValidatorClient emailValidatorClient;

    public EmailValidatorService(EmailValidatorClient emailValidatorClient) {
        this.emailValidatorClient = emailValidatorClient;
    }


    public EmailValidationResponse validateEmail(
            String email){
        return emailValidatorClient.validateEmail(access_key,email,1);
    }
}
