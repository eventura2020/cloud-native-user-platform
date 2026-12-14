package com.eventura.userservice.service;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Email ou palavra-passe incorretos");
    }
}