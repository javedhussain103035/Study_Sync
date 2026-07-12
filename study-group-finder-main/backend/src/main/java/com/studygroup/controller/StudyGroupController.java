package com.studygroup.controller;

import com.studygroup.dto.Dto;
import com.studygroup.service.StudyGroupService;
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
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Tag(name = "Study Groups", description = "Create, search, join, and manage study groups")
public class StudyGroupController {

    private final StudyGroupService groupService;

    @PostMapping
    @Operation(summary = "Create a new study group", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.Group> create(@Valid @RequestBody Dto.CreateGroup req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body((Dto.Group) groupService.createGroup(req, auth.getName()));
    }

    @GetMapping
    @Operation(summary = "Search / list all groups")
    public ResponseEntity<List<Dto.Group>> search(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) Boolean isOnline,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok((List<Dto.Group>)(List<?>) groupService.searchGroups(subject, isOnline, status));
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Groups sorted by highest average rating")
    public ResponseEntity<List<Dto.Group>> leaderboard() {
        return ResponseEntity.ok((List<Dto.Group>)(List<?>) groupService.getLeaderboard());
    }

    @GetMapping("/my")
    @Operation(summary = "My joined groups", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<List<Dto.Group>> myGroups(Authentication auth) {
        return ResponseEntity.ok((List<Dto.Group>)(List<?>) groupService.getMyGroups(auth.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get group details by ID")
    public ResponseEntity<Dto.Group> getById(@PathVariable Long id) {
        return ResponseEntity.ok((Dto.Group) groupService.getGroupById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a group (creator only)", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.Group> update(@PathVariable Long id,
                                             @Valid @RequestBody Dto.CreateGroup req,
                                             Authentication auth) {
        return ResponseEntity.ok((Dto.Group) groupService.updateGroup(id, req, auth.getName()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a group (creator only)", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        groupService.deleteGroup(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/join")
    @Operation(summary = "Join a study group", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<String> join(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(groupService.joinGroup(id, auth.getName()));
    }

    @PostMapping("/{id}/leave")
    @Operation(summary = "Leave a study group", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<String> leave(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(groupService.leaveGroup(id, auth.getName()));
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "Get all members of a group")
    public ResponseEntity<List<Dto.UserResp>> members(@PathVariable Long id) {
        return ResponseEntity.ok((List<Dto.UserResp>)(List<?>) groupService.getMembers(id));
    }
}
