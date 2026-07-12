package com.studygroup.service;

import com.studygroup.dto.Dto;
import com.studygroup.entity.User;
import com.studygroup.exception.BadRequestException;
import com.studygroup.exception.ResourceNotFoundException;
import com.studygroup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Dto.UserResp getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return Dto.UserResp.from(user);
    }

    @Transactional
    public Dto.UserResp updateProfile(String email, UpdateProfileRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (req.name() != null && !req.name().isBlank()) user.setName(req.name());
        if (req.department() != null) user.setDepartment(req.department());
        if (req.bio() != null) user.setBio(req.bio());

        if (req.newPassword() != null && !req.newPassword().isBlank()) {
            if (req.currentPassword() == null ||
                !passwordEncoder.matches(req.currentPassword(), user.getPassword())) {
                throw new BadRequestException("Current password is incorrect");
            }
            if (req.newPassword().length() < 6) {
                throw new BadRequestException("New password must be at least 6 characters");
            }
            user.setPassword(passwordEncoder.encode(req.newPassword()));
        }

        return Dto.UserResp.from(userRepository.save(user));
    }

    public List<Dto.UserResp> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> (Dto.UserResp) Dto.UserResp.from(u))
                .toList();
    }

    public record UpdateProfileRequest(String name, String department, String bio,
                                       String currentPassword, String newPassword) {}
}
