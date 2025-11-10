package com.fd.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value =  HttpStatus.INTERNAL_SERVER_ERROR)
public class EmailProcessingException extends RuntimeException {
    public EmailProcessingException(String message){
        super(message);
    }

    public EmailProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}