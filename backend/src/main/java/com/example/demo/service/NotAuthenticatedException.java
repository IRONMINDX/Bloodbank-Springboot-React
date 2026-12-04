package com.example.demo.service;

public class NotAuthenticatedException extends RuntimeException {

    public NotAuthenticatedException() {
        super("Authentication is required");
    }
}
