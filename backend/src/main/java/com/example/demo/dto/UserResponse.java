package com.example.demo.dto;

import com.example.demo.entity.Role;

public class UserResponse {

    private String message;
    private String email;
    private Role role;

    public UserResponse(String message, String email, Role role) {
        this.message = message;
        this.email = email;
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}
