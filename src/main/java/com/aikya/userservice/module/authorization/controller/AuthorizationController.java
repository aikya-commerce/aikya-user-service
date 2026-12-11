package com.aikya.userservice.module.authorization.controller;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/access")
public class AuthorizationController {
 @GetMapping("/me")
 public AccessDetails currentAccess(@AuthenticationPrincipal Jwt jwt){
  List<String> roles=jwt.getClaimAsStringList("roles");
  return new AccessDetails(jwt.getSubject(),jwt.getClaimAsString("email"),roles==null?List.of():roles);
 }
 public record AccessDetails(String userId,String email,List<String> roles){}
}
