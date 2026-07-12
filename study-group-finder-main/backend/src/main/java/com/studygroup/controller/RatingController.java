package com.studygroup.controller;

import com.studygroup.dto.Dto;
import com.studygroup.service.RatingService;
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
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Tag(name = "Ratings", description = "Rate study groups")
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    @Operation(summary = "Rate a study group (members only)", security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<Dto.RatingResp> rate(@Valid @RequestBody Dto.CreateRating req,
                                                Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body((Dto.RatingResp) ratingService.createRating(req, auth.getName()));
    }

    @GetMapping("/group/{groupId}")
    @Operation(summary = "Get all ratings for a group")
    public ResponseEntity<List<Dto.RatingResp>> byGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok((List<Dto.RatingResp>)(List<?>) ratingService.getRatingsByGroup(groupId));
    }

    @GetMapping("/group/{groupId}/average")
    @Operation(summary = "Get average rating for a group")
    public ResponseEntity<Double> average(@PathVariable Long groupId) {
        return ResponseEntity.ok(ratingService.getAverageRating(groupId));
    }
}
