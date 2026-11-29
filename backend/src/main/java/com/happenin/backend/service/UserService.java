
package com.happenin.backend.service;

import com.happenin.backend.dto.UserRegistrationRequest;
import com.happenin.backend.dto.UserRegistrationResponse;
import com.happenin.backend.dto.UserLoginRequest;
import com.happenin.backend.dto.UserLoginResponse;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // NORMAL ATTENDEE REGISTRATION
    public UserRegistrationResponse registerUser(
            UserRegistrationRequest request) {

        return createUser(request, UserRole.ATTENDEE);
    }

    // ORGANIZER REGISTRATION
    public UserRegistrationResponse registerOrganizer(
            UserRegistrationRequest request) {

        return createUser(request, UserRole.ORGANIZER);
    }

    // COMMON USER CREATION METHOD
    private UserRegistrationResponse createUser(
            UserRegistrationRequest request,
            UserRole role) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered!");
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        User savedUser = userRepository.save(user);

        return new UserRegistrationResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "Registration successful!"
        );
    }

    // USER LOGIN
    public UserLoginResponse loginUser(UserLoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password!"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password!");
        }

        return new UserLoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                "Login successful!"
        );
    }
}
