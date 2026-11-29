
package com.happenin.backend.service;

import com.happenin.backend.admindto.AdminUserResponse;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers(Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found."));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new RuntimeException(
                    "Access denied. Only administrators can view all users.");
        }

        return userRepository.findAll()
                .stream()
                .map(user -> new AdminUserResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole().name(),
                        user.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public long getTotalUsers(Long adminId) {
        verifyAdmin(adminId);
        return userRepository.count();
    }

    private void verifyAdmin(Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found."));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Admin access required.");
        }
    }
}
