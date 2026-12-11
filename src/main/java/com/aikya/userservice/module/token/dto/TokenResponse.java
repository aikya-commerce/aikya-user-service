package com.aikya.userservice.module.token.dto;
public record TokenResponse(String accessToken,String tokenType,long expiresIn) {}
