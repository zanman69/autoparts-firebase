package com.example.vaadindashboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT)
public class ResourceInUseException extends RuntimeException {
    
    public ResourceInUseException() {
        super();
    }
    
    public ResourceInUseException(String message) {
        super(message);
    }
    
    public ResourceInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}
