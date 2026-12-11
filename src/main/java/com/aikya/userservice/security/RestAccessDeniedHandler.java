package com.aikya.userservice.security;
import java.io.IOException;
import java.time.Instant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import com.aikya.userservice.exception.ErrorResponse;
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {
 private final ObjectMapper mapper;
 public RestAccessDeniedHandler(ObjectMapper mapper){this.mapper=mapper;}
 @Override public void handle(HttpServletRequest req,HttpServletResponse res,AccessDeniedException ex)throws IOException,ServletException{
  res.setStatus(403); res.setContentType(MediaType.APPLICATION_JSON_VALUE);
  mapper.writeValue(res.getOutputStream(),new ErrorResponse(Instant.now(),403,"ACCESS_DENIED","You do not have permission to access this resource",req.getRequestURI(),MDC.get("correlationId")));
 }
}
