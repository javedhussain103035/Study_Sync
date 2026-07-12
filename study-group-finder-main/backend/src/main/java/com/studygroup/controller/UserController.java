package com.studygroup.controller;

import com.studygroup.dto.Dto;
import com.studygroup.entity.User;
import com.studygroup.exception.ResourceNotFoundException;
import com.studygroup.repository.UserRepository;
import com.studygroup.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile endpoints")
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile",
               security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.UserResp> me(Authentication auth) {
        return ResponseEntity.ok(userService.getProfile(auth.getName()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile",
               security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.UserResp> updateMe(Authentication auth,
                                                   @RequestBody UserService.UpdateProfileRequest req) {
        return ResponseEntity.ok(userService.updateProfile(auth.getName(), req));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID",
               security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.UserResp> getById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return ResponseEntity.ok((Dto.UserResp) Dto.UserResp.from(user));
    }

    @GetMapping
    @Operation(summary = "List all users (admin)",
               security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<List<Dto.UserResp>> allUsers() {
        return ResponseEntity.ok((List<Dto.UserResp>)(List<?>) userService.getAllUsers());
    }
}
