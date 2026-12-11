package com.aikya.userservice.config;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
@Configuration
public class JwtConfig {
 @Bean SecretKey jwtSecretKey(@Value("${aikya.security.jwt.secret}") String configuredSecret){
  final byte[] bytes;
  try{bytes=Base64.getDecoder().decode(configuredSecret);}
  catch(IllegalArgumentException ex){throw new IllegalStateException("JWT_SECRET must be Base64-encoded random bytes",ex);}
  if(bytes.length<32)throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes (256 bits) for HS256");
  return new SecretKeySpec(bytes,"HmacSHA256");
 }
 @Bean JwtEncoder jwtEncoder(SecretKey key){return new NimbusJwtEncoder(new ImmutableSecret<SecurityContext>(key));}
 @Bean JwtDecoder jwtDecoder(SecretKey key,@Value("${aikya.security.jwt.issuer}") String issuer){
  NimbusJwtDecoder decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
  decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));return decoder;
 }
}
