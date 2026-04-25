package com.example.librarymanagementbackend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidRequestExc extends RuntimeException {
    public InvalidRequestExc(String message){
        super(message);
    }

}
