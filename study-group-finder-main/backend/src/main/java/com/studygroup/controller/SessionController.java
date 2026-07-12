package com.studygroup.controller;

import com.studygroup.dto.Dto;
import com.studygroup.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Sessions", description = "Schedule and manage study sessions")
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    @Operation(summary = "Schedule a new session (creator only)", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.SessionResp> create(@Valid @RequestBody Dto.CreateSession req,
                                                   Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body((Dto.SessionResp) sessionService.createSession(req, auth.getName()));
    }

    @GetMapping("/group/{groupId}")
    @Operation(summary = "Get all sessions for a group")
    public ResponseEntity<List<Dto.SessionResp>> byGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok((List<Dto.SessionResp>)(List<?>) sessionService.getSessionsByGroup(groupId));
    }

    @PatchMapping("/{sessionId}/cancel")
    @Operation(summary = "Cancel a session (creator only)", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.SessionResp> cancel(@PathVariable Long sessionId, Authentication auth) {
        return ResponseEntity.ok((Dto.SessionResp) sessionService.cancelSession(sessionId, auth.getName()));
    }
}
