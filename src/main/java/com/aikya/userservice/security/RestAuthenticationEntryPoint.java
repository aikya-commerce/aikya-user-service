package com.aikya.userservice.security;
import java.io.IOException;
import java.time.Instant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.aikya.userservice.exception.ErrorResponse;
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
 private final ObjectMapper mapper;
 public RestAuthenticationEntryPoint(ObjectMapper mapper){this.mapper=mapper;}
 @Override public void commence(HttpServletRequest req,HttpServletResponse res,AuthenticationException ex)throws IOException,ServletException{
  res.setStatus(401); res.setContentType(MediaType.APPLICATION_JSON_VALUE);
  mapper.writeValue(res.getOutputStream(),new ErrorResponse(Instant.now(),401,"AUTHENTICATION_REQUIRED","Authentication is required to access this resource",req.getRequestURI(),MDC.get("correlationId")));
 }
}
