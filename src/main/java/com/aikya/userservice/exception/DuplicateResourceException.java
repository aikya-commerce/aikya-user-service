package com.aikya.userservice.exception;
import org.springframework.http.HttpStatus;
public class DuplicateResourceException extends BaseException {
 public DuplicateResourceException(String message){super("RESOURCE_ALREADY_EXISTS",message,HttpStatus.CONFLICT);}
}
