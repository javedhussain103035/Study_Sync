package com.studygroup.dto;

import com.studygroup.entity.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

public class Dto {

    // ── Auth DTOs ──────────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Register {
        @NotBlank private String name;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
        private String department;
        private String bio;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Login {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Auth {
        private String token;
        private String email;
        private String name;
        private Long userId;
    }

    // ── User DTOs ──────────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UserResp {
        private Long id;
        private String name;
        private String email;
        private String department;
        private String bio;
        private String role;

        public static UserResp from(User u) {
            return new UserResp(u.getId(), u.getName(), u.getEmail(),
                    u.getDepartment(), u.getBio(), u.getRole().name());
        }
    }

    // ── StudyGroup DTOs ────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateGroup {
        @NotBlank private String name;
        @NotBlank private String subject;
        private String description;
        private String location;
        private Boolean isOnline = false;
        @Min(2) @Max(50) private Integer maxMembers = 10;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Group {
        private Long id;
        private String name;
        private String subject;
        private String description;
        private String location;
        private Boolean isOnline;
        private Integer maxMembers;
        private long currentMembers;
        private String status;
        private UserResp creator;
        private Double averageRating;
        private LocalDateTime createdAt;

        public static Dto.Group from(StudyGroup g, long memberCount, Double avgRating) {
            Dto.Group r = new Dto.Group();
            r.id = g.getId();
            r.name = g.getName();
            r.subject = g.getSubject();
            r.description = g.getDescription();
            r.location = g.getLocation();
            r.isOnline = g.getIsOnline();
            r.maxMembers = g.getMaxMembers();
            r.currentMembers = memberCount;
            r.status = g.getStatus().name();
            r.creator = UserResp.from(g.getCreator());
            r.averageRating = avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : null;
            r.createdAt = g.getCreatedAt();
            return r;
        }
    }

    // ── Session DTOs ───────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateSession {
        @NotNull private Long groupId;
        @NotNull private LocalDateTime scheduledAt;
        private Integer durationMinutes = 60;
        private String topic;
        private String meetLink;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class SessionResp {
        private Long id;
        private Long groupId;
        private String groupName;
        private LocalDateTime scheduledAt;
        private Integer durationMinutes;
        private String topic;
        private String meetLink;
        private String status;

        public static SessionResp from(Session s) {
            return new SessionResp(s.getId(), s.getGroup().getId(),
                    s.getGroup().getName(), s.getScheduledAt(),
                    s.getDurationMinutes(), s.getTopic(), s.getMeetLink(),
                    s.getStatus().name());
        }
    }

    // ── Rating DTOs ────────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateRating {
        @NotNull private Long groupId;
        @NotNull @Min(1) @Max(5) private Integer score;
        @Size(max = 500) private String comment;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RatingResp {
        private Long id;
        private Integer score;
        private String comment;
        private String raterName;
        private LocalDateTime createdAt;

        public static RatingResp from(Rating r) {
            return new RatingResp(r.getId(), r.getScore(), r.getComment(),
                    r.getRater().getName(), r.getCreatedAt());
        }
    }

    // ── Chat DTOs ──────────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ChatReq {
        private Long groupId;
        private String content;
        private String senderEmail;
        private ChatMessage.MessageType type = ChatMessage.MessageType.CHAT;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ChatResp {
        private Long id;
        private Long groupId;
        private String senderName;
        private String senderEmail;
        private String content;
        private LocalDateTime sentAt;
        private String type;

        public static ChatResp from(ChatMessage m) {
            return new ChatResp(m.getId(), m.getGroup().getId(),
                    m.getSender().getName(), m.getSender().getEmail(),
                    m.getContent(), m.getSentAt(), m.getType().name());
        }
    }
}