package com.aikya.userservice.exception;
import org.springframework.http.HttpStatus;
public class InvalidRequestException extends BaseException {
 public InvalidRequestException(String message){super("INVALID_REQUEST",message,HttpStatus.BAD_REQUEST);}
}
