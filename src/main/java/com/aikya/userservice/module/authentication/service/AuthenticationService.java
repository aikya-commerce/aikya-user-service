package com.aikya.userservice.module.authentication.service;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import com.aikya.userservice.entity.User;
import com.aikya.userservice.exception.InvalidCredentialsException;
import com.aikya.userservice.exception.InvalidRequestException;
import com.aikya.userservice.module.authentication.dto.LoginRequest;
import com.aikya.userservice.module.token.dto.TokenResponse;
import com.aikya.userservice.module.token.service.JwtService;
import com.aikya.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthenticationService {
 private static final Logger log=LoggerFactory.getLogger(AuthenticationService.class);
 private final AuthenticationManager manager; private final UserRepository users; private final JwtService jwt;
 public AuthenticationService(AuthenticationManager manager,UserRepository users,JwtService jwt){this.manager=manager;this.users=users;this.jwt=jwt;}
 @Transactional(readOnly=true)
 public TokenResponse login(LoginRequest request){
  if(request.password().getBytes(StandardCharsets.UTF_8).length>72)
   throw new InvalidRequestException("Password must not exceed 72 UTF-8 bytes");
  String email=request.email().trim().toLowerCase(Locale.ROOT);
  try{manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email,request.password()));}
  catch(AuthenticationException ex){log.warn("Authentication failed");throw new InvalidCredentialsException();}
  User user=users.findByEmail(email).orElseThrow(InvalidCredentialsException::new);
  List<String> roles=user.getRoles().stream().map(r->r.getName().name()).sorted().toList();
  String token=jwt.generateAccessToken(user.getId(),user.getEmail(),roles);
  log.info("Authentication succeeded userId={} roleCount={}",user.getId(),roles.size());
  return new TokenResponse(token,"Bearer",jwt.getExpiresInSeconds());
 }
}
