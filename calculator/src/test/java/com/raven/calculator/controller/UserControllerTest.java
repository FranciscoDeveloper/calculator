package com.raven.calculator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.raven.calculator.model.EmailValidationResponse;
import com.raven.calculator.model.User;
import com.raven.calculator.service.EmailValidatorService;
import com.raven.calculator.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private EmailValidatorService emailValidatorService;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    void register_withValidEmail_shouldReturn200AndSuccessMessage() throws Exception {
        User user = new User();
        user.setUsername("alice");
        user.setEmail("alice@example.com");
        user.setPassword("secret");

        EmailValidationResponse validResponse = new EmailValidationResponse();
        validResponse.setFormatValid(true);
        validResponse.setSmtpCheck(true);

        when(emailValidatorService.validateEmail("alice@example.com")).thenReturn(validResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("201"))
                .andExpect(jsonPath("$.message").value("created successfully"))
                .andExpect(jsonPath("$.detail").value("[]"));

        verify(userService, times(1)).register(any(User.class));
    }

    @Test
    void register_withInvalidEmail_shouldReturn400AndErrorMessage() throws Exception {
        User user = new User();
        user.setUsername("spammer");
        user.setEmail("disposable@tempmail.com");
        user.setPassword("pass");

        EmailValidationResponse invalidResponse = new EmailValidationResponse();
        invalidResponse.setFormatValid(false);
        invalidResponse.setSmtpCheck(false);

        when(emailValidatorService.validateEmail("disposable@tempmail.com")).thenReturn(invalidResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("400"))
                .andExpect(jsonPath("$.message").value("Email validation failed"));

        verify(userService, never()).register(any(User.class));
    }

    @Test
    void register_withSmtpFailOnly_shouldReturn400() throws Exception {
        User user = new User();
        user.setUsername("test");
        user.setEmail("test@fakedomainnorelay.com");
        user.setPassword("pass");

        EmailValidationResponse partialFail = new EmailValidationResponse();
        partialFail.setFormatValid(true);
        partialFail.setSmtpCheck(false);

        when(emailValidatorService.validateEmail("test@fakedomainnorelay.com")).thenReturn(partialFail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).register(any(User.class));
    }

    @Test
    void register_withFormatFailOnly_shouldReturn400() throws Exception {
        User user = new User();
        user.setUsername("test");
        user.setEmail("bademail");
        user.setPassword("pass");

        EmailValidationResponse partialFail = new EmailValidationResponse();
        partialFail.setFormatValid(false);
        partialFail.setSmtpCheck(true);

        when(emailValidatorService.validateEmail("bademail")).thenReturn(partialFail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).register(any(User.class));
    }

    @Test
    void login_withValidCredentials_shouldReturn200WithTokenInDetail() throws Exception {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("secret");

        when(userService.login(any(User.class))).thenReturn("generated.jwt.token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("201"))
                .andExpect(jsonPath("$.message").value("authenticated successfully"))
                .andExpect(jsonPath("$.detail").value("[generated.jwt.token]"));
    }

    @Test
    void login_withInvalidCredentials_shouldReturn404() throws Exception {
        User user = new User();
        user.setUsername("nobody");
        user.setPassword("wrong");

        when(userService.login(any(User.class))).thenReturn(null);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.message").value("User Not Found"))
                .andExpect(jsonPath("$.detail").value("[]"));
    }

    @Test
    void login_responseDetail_shouldWrapTokenInSquareBrackets() throws Exception {
        User user = new User();
        user.setUsername("bob");
        user.setPassword("pass");

        when(userService.login(any(User.class))).thenReturn("abc.def.ghi");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(jsonPath("$.detail").value("[abc.def.ghi]"));
    }
}
