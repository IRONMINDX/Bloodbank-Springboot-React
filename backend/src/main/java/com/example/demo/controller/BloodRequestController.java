package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import com.example.demo.dto.BloodRequestRequest;
import com.example.demo.dto.BloodRequestResponse;
import com.example.demo.dto.RequestStatusRequest;
import com.example.demo.service.AccessDeniedException;
import com.example.demo.service.BloodRequestNotFoundException;
import com.example.demo.service.BloodRequestService;
import com.example.demo.service.NotAuthenticatedException;
import com.example.demo.service.UserService;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/requests")
public class BloodRequestController {

    private final BloodRequestService bloodRequestService;
    private final UserService userService;

    public BloodRequestController(BloodRequestService bloodRequestService, UserService userService) {
        this.bloodRequestService = bloodRequestService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<BloodRequestResponse>> getAllRequests() {
        return ResponseEntity.ok(bloodRequestService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BloodRequestResponse> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.findById(id));
    }

    @PostMapping
    public ResponseEntity<BloodRequestResponse> createRequest(
            @Valid @RequestBody BloodRequestRequest request,
            HttpSession session) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bloodRequestService.create(request, userService.requireAuthenticatedUser(session)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BloodRequestResponse> updateRequest(
            @PathVariable Long id,
            @Valid @RequestBody BloodRequestRequest request,
            HttpSession session) {
        return ResponseEntity.ok(bloodRequestService.update(id, request, userService.requireAuthenticatedUser(session)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id, HttpSession session) {
        bloodRequestService.delete(id, userService.requireAuthenticatedUser(session));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<BloodRequestResponse> updateRequestStatus(
            @PathVariable Long id,
            @Valid @RequestBody RequestStatusRequest request,
            HttpSession session) {
        return ResponseEntity.ok(bloodRequestService.updateStatus(
                id, request, userService.requireAuthenticatedUser(session)));
    }

    @ExceptionHandler(BloodRequestNotFoundException.class)
    public ResponseEntity<String> handleRequestNotFound(BloodRequestNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(NotAuthenticatedException.class)
    public ResponseEntity<String> handleNotAuthenticated(NotAuthenticatedException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(exception.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
    }
}
