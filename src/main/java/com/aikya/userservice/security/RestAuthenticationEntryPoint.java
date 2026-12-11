package com.aikya.userservice.security;
import java.io.IOException;
import java.time.Instant;
import tools.jackson.databind.json.JsonMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.aikya.userservice.exception.ErrorResponse;
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
 private static final Logger log=LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);
 private final JsonMapper mapper;
 public RestAuthenticationEntryPoint(JsonMapper mapper){this.mapper=mapper;}
 @Override public void commence(HttpServletRequest req,HttpServletResponse res,AuthenticationException ex)throws IOException,ServletException{
  log.warn("Authentication required method={} path={}",req.getMethod(),req.getRequestURI());
  res.setStatus(401);res.setContentType(MediaType.APPLICATION_JSON_VALUE);
  mapper.writeValue(res.getOutputStream(),new ErrorResponse(Instant.now(),401,"AUTHENTICATION_REQUIRED","Authentication is required to access this resource",req.getRequestURI(),MDC.get("correlationId")));
 }
}
