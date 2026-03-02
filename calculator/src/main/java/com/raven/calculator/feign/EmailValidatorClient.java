package com.raven.calculator.feign;

import com.raven.calculator.model.EmailValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        url = "http://apilayer.net",
        name = "apilayer"
)
public interface EmailValidatorClient {

    @GetMapping("/api/check")
    EmailValidationResponse validateEmail(
            @RequestParam("access_key") String accessKey,
            @RequestParam("email") String email,
            @RequestParam("smtp") Integer smtp
    );
}
