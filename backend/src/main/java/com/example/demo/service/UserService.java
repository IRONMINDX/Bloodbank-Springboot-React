package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;

import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

    private static final String USER_ID_SESSION_KEY = "authenticatedUserId";

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse signup(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(Role.USER);
        userRepository.save(user);

        return toResponse("Signup successful", user);
    }

    @Transactional(readOnly = true)
    public UserResponse login(UserRequest request, HttpSession session) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.getPassword().equals(request.getPassword())) {
            throw new InvalidCredentialsException();
        }

        session.setAttribute(USER_ID_SESSION_KEY, user.getId());
        return toResponse("Login successful", user);
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(HttpSession session) {
        return toResponse("Authenticated", requireAuthenticatedUser(session));
    }

    @Transactional(readOnly = true)
    public User requireAuthenticatedUser(HttpSession session) {
        Object storedUserId = session.getAttribute(USER_ID_SESSION_KEY);
        if (!(storedUserId instanceof Long userId)) {
            throw new NotAuthenticatedException();
        }

        return userRepository.findById(userId)
                .orElseThrow(NotAuthenticatedException::new);
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    private UserResponse toResponse(String message, User user) {
        return new UserResponse(message, user.getEmail(), user.getRole());
    }
}
