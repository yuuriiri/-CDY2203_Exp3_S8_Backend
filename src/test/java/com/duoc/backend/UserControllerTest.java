package com.duoc.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void registerUserShouldReturnCreatedWhenValid() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("luna");
        request.setEmail("luna@mail.com");
        request.setPassword("pass123");

        User savedUser = new User();
        savedUser.setId(1);
        savedUser.setUsername("luna");
        savedUser.setEmail("luna@mail.com");

        when(userService.registerUser(any())).thenReturn(savedUser);

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertInstanceOf(UserResponse.class, response.getBody());
        UserResponse body = (UserResponse) response.getBody();
        assertEquals("luna", body.getUsername());
        assertEquals("luna@mail.com", body.getEmail());
    }

    @Test
    void registerUserShouldReturnBadRequestWhenUsernameAlreadyExists() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("luna");
        request.setEmail("luna@mail.com");
        request.setPassword("pass123");

        when(userService.registerUser(any())).thenThrow(new IllegalArgumentException("Username already exists"));

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertInstanceOf(Map.class, response.getBody());
        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();
        assertEquals("Username already exists", error.get("message"));
    }

    @Test
    void registerUserShouldReturnBadRequestWhenEmailAlreadyExists() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("luna");
        request.setEmail("luna@mail.com");
        request.setPassword("pass123");

        when(userService.registerUser(any())).thenThrow(new IllegalArgumentException("Email already exists"));

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();
        assertEquals("Email already exists", error.get("message"));
    }

    @Test
    void registerUserShouldReturnBadRequestWhenFieldsAreBlank() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("");
        request.setEmail("");
        request.setPassword("");

        when(userService.registerUser(any()))
                .thenThrow(new IllegalArgumentException("Username, email and password are required"));

        ResponseEntity<?> response = userController.registerUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, String> error = (Map<String, String>) response.getBody();
        assertEquals("Username, email and password are required", error.get("message"));
    }
}