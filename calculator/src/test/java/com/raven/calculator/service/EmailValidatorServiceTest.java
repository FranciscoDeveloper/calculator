package com.raven.calculator.service;

import com.raven.calculator.feign.EmailValidatorClient;
import com.raven.calculator.model.EmailValidationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailValidatorServiceTest {

    @Mock
    private EmailValidatorClient emailValidatorClient;

    @InjectMocks
    private EmailValidatorService emailValidatorService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailValidatorService, "access_key", "test-api-key");
    }

    @Test
    void validateEmail_shouldCallFeignClientWithCorrectParameters() {
        String email = "user@example.com";
        EmailValidationResponse mockResponse = new EmailValidationResponse();
        when(emailValidatorClient.validateEmail("test-api-key", email, 1)).thenReturn(mockResponse);

        emailValidatorService.validateEmail(email);

        verify(emailValidatorClient, times(1)).validateEmail("test-api-key", email, 1);
    }

    @Test
    void validateEmail_shouldReturnResponseFromFeignClient() {
        String email = "user@example.com";
        EmailValidationResponse expected = new EmailValidationResponse();
        expected.setFormatValid(true);
        expected.setSmtpCheck(true);
        expected.setEmail(email);

        when(emailValidatorClient.validateEmail("test-api-key", email, 1)).thenReturn(expected);

        EmailValidationResponse result = emailValidatorService.validateEmail(email);

        assertNotNull(result);
        assertTrue(result.isFormatValid());
        assertTrue(result.isSmtpCheck());
        assertEquals(email, result.getEmail());
    }

    @Test
    void validateEmail_withInvalidEmail_shouldReturnFailedValidationResponse() {
        String invalidEmail = "notanemail";
        EmailValidationResponse mockResponse = new EmailValidationResponse();
        mockResponse.setFormatValid(false);
        mockResponse.setSmtpCheck(false);

        when(emailValidatorClient.validateEmail("test-api-key", invalidEmail, 1)).thenReturn(mockResponse);

        EmailValidationResponse result = emailValidatorService.validateEmail(invalidEmail);

        assertFalse(result.isFormatValid());
        assertFalse(result.isSmtpCheck());
    }

    @Test
    void validateEmail_shouldAlwaysPassSmtpFlagAsOne() {
        String email = "test@test.com";
        when(emailValidatorClient.validateEmail(anyString(), anyString(), anyInt()))
                .thenReturn(new EmailValidationResponse());

        emailValidatorService.validateEmail(email);

        verify(emailValidatorClient).validateEmail(anyString(), anyString(), eq(1));
    }

    @Test
    void validateEmail_shouldUseInjectedApiKey() {
        String email = "check@example.com";
        when(emailValidatorClient.validateEmail(eq("test-api-key"), eq(email), eq(1)))
                .thenReturn(new EmailValidationResponse());

        emailValidatorService.validateEmail(email);

        verify(emailValidatorClient).validateEmail(eq("test-api-key"), eq(email), eq(1));
    }
}
