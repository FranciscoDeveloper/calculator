package com.raven.calculator.controller;

import com.raven.calculator.model.EmailValidationResponse;
import com.raven.calculator.model.Response;
import com.raven.calculator.model.User;
import com.raven.calculator.service.EmailValidatorService;
import com.raven.calculator.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final EmailValidatorService emailValidatorService;
    private final UserService userService;

    public UserController(EmailValidatorService emailValidatorService, UserService userService) {
        this.emailValidatorService = emailValidatorService;
        this.userService = userService;
    }
    @PostMapping(path = "auth/register")
    public ResponseEntity<Response> register(@RequestBody  User user) {
        EmailValidationResponse response
         = emailValidatorService.validateEmail(user.getEmail());
        if(response.isSmtpCheck() && response.isFormatValid()){
            userService.register(user);
        }else{

            return ResponseEntity.status(400).body(
                    Response.builder().status("400").message("Email validation failed").
                            detail("[ Disposable  email  addresses are not allowed]").build()
            );
        }
        return ResponseEntity.ok().body(Response.builder().status("201").message("created successfully").
                detail("[]").build());
    }

    @PostMapping("auth/login")
    public ResponseEntity<Response> login(@RequestBody  User user) {
        String token = userService.login(user);
        if(token != null){
            return ResponseEntity.ok().body(Response.builder().status("201").message("authenticated successfully").
                    detail("["+token+"]").build());
        }else{
            return ResponseEntity.status(404).body(Response.builder().status("404").
                    message("User Not Found").
                    detail("[]").build());
        }
    }
}
