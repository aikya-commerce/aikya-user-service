package com.aikya.userservice.exception;
import org.springframework.http.HttpStatus;
public class InvalidCredentialsException extends BaseException {
 public InvalidCredentialsException(){super("INVALID_CREDENTIALS","Email or password is incorrect",HttpStatus.UNAUTHORIZED);}
}
