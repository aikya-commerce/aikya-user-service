package com.aikya.userservice.module.authorization.controller;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/access")
public class AuthorizationController {
 private static final Logger log=LoggerFactory.getLogger(AuthorizationController.class);
 @GetMapping("/me")
 public AccessDetails currentAccess(@AuthenticationPrincipal Jwt jwt){
  List<String> roles=jwt.getClaimAsStringList("roles");
  List<String> safeRoles=roles==null?List.of():roles;
  log.info("Authenticated access details requested userId={} roleCount={}",jwt.getSubject(),safeRoles.size());
  return new AccessDetails(jwt.getSubject(),jwt.getClaimAsString("email"),safeRoles);
 }
 public record AccessDetails(String userId,String email,List<String> roles){}
}
