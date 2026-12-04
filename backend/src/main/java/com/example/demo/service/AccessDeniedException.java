package com.example.demo.service;

public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException() {
        super("You do not have permission to perform this action");
    }
}
