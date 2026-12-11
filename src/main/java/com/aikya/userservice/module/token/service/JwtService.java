package com.aikya.userservice.module.token.service;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
@Service
public class JwtService {
 private static final Logger log=LoggerFactory.getLogger(JwtService.class);
 private final JwtEncoder encoder; private final String issuer; private final long ttl;
 public JwtService(JwtEncoder encoder,@Value("${aikya.security.jwt.issuer}") String issuer,@Value("${aikya.security.jwt.access-token-ttl-seconds:900}") long ttl){
  this.encoder=encoder;this.issuer=issuer;this.ttl=ttl;
 }
 public String generateAccessToken(Long userId,String email,List<String> roles){
  Instant now=Instant.now();
  JwtClaimsSet claims=JwtClaimsSet.builder().issuer(issuer).subject(userId.toString()).issuedAt(now).expiresAt(now.plusSeconds(ttl)).claim("email",email).claim("roles",roles).build();
  JwsHeader headers=JwsHeader.with(MacAlgorithm.HS256).build();
  String token=encoder.encode(JwtEncoderParameters.from(headers,claims)).getTokenValue();
  log.info("JWT access token issued userId={} roleCount={} expiresInSeconds={}",userId,roles.size(),ttl);
  return token;
 }
 public long getExpiresInSeconds(){return ttl;}
}
