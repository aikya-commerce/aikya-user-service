package com.aikya.userservice.config;
import com.aikya.userservice.module.authentication.service.DatabaseUserDetailsService;
import com.aikya.userservice.security.JwtRoleConverter;
import com.aikya.userservice.security.RestAccessDeniedHandler;
import com.aikya.userservice.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean AuthenticationManager authenticationManager(DatabaseUserDetailsService details,PasswordEncoder encoder){
  DaoAuthenticationProvider provider=new DaoAuthenticationProvider(details);provider.setPasswordEncoder(encoder);return new ProviderManager(provider);
 }
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http,JwtRoleConverter converter,
  RestAuthenticationEntryPoint entryPoint,RestAccessDeniedHandler denied)throws Exception{
  http.csrf(AbstractHttpConfigurer::disable)
   .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .exceptionHandling(e->e.authenticationEntryPoint(entryPoint).accessDeniedHandler(denied))
   .authorizeHttpRequests(a->a
    .requestMatchers(HttpMethod.POST,"/api/v1/auth/register","/api/v1/auth/login").permitAll()
    .requestMatchers("/actuator/health","/actuator/health/**").permitAll()
    .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
    .requestMatchers("/api/v1/customer/**").hasRole("CUSTOMER")
    .anyRequest().authenticated())
   .oauth2ResourceServer(o->o.authenticationEntryPoint(entryPoint).accessDeniedHandler(denied)
    .jwt(j->j.jwtAuthenticationConverter(converter)));
  return http.build();
 }
}
