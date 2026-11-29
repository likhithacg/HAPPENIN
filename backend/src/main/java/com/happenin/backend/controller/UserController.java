
package com.happenin.backend.controller;

import com.happenin.backend.dto.UserRegistrationRequest;
import com.happenin.backend.dto.UserRegistrationResponse;
import com.happenin.backend.dto.UserLoginRequest;
import com.happenin.backend.dto.UserLoginResponse;
import com.happenin.backend.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // USER REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @RequestBody UserRegistrationRequest request) {

        try {
            UserRegistrationResponse response =
                    userService.registerUser(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // USER LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody UserLoginRequest request) {

        try {
            UserLoginResponse response =
                    userService.loginUser(request);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());
        }
    }
}
