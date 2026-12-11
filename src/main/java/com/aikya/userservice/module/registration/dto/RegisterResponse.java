package com.aikya.userservice.module.registration.dto;
import java.util.Set;
public record RegisterResponse(Long userId,String email,String status,Set<String> roles) {}
