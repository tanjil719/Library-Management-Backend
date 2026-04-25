package com.example.librarymanagementbackend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundExc extends RuntimeException{
    public ResourceNotFoundExc(String message){
        super(message);
    }

}
