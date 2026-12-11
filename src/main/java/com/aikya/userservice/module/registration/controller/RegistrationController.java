package com.aikya.userservice.module.registration.controller;
import com.aikya.userservice.module.registration.dto.RegisterRequest;
import com.aikya.userservice.module.registration.dto.RegisterResponse;
import com.aikya.userservice.module.registration.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/auth")
public class RegistrationController {
 private final RegistrationService service;
 public RegistrationController(RegistrationService service){this.service=service;}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
 public RegisterResponse register(@Valid @RequestBody RegisterRequest request){return service.register(request);}
}
