package com.example.librarymanagementbackend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ResourceAlreadyExistExc extends RuntimeException {
    public ResourceAlreadyExistExc(String message) {
        super(message);
    }
}
