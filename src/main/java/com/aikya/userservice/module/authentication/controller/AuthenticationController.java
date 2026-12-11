package com.aikya.userservice.module.authentication.controller;
import com.aikya.userservice.module.authentication.dto.LoginRequest;
import com.aikya.userservice.module.authentication.service.AuthenticationService;
import com.aikya.userservice.module.token.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
 private final AuthenticationService service;
 public AuthenticationController(AuthenticationService service){this.service=service;}
 @PostMapping("/login") public TokenResponse login(@Valid @RequestBody LoginRequest request){return service.login(request);}
}
