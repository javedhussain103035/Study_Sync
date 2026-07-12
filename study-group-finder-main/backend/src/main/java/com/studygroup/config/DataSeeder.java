package com.studygroup.config;

import com.studygroup.entity.*;
import com.studygroup.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(UserRepository userRepo,
                               StudyGroupRepository groupRepo,
                               GroupMemberRepository memberRepo,
                               SessionRepository sessionRepo,
                               RatingRepository ratingRepo,
                               PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() > 0) return;

            // ── Users ────────────────────────────────────────────────────────
            User alice = userRepo.save(User.builder()
                    .name("Alice Johnson").email("alice@example.com")
                    .password(encoder.encode("password1234"))
                    .department("Computer Science").bio("Love algorithms!")
                    .role(User.Role.STUDENT).build());

            User bob = userRepo.save(User.builder()
                    .name("Bob Smith").email("bob@example.com")
                    .password(encoder.encode("password123"))
                    .department("Mathematics").bio("Math enthusiast")
                    .role(User.Role.STUDENT).build());

            User carol = userRepo.save(User.builder()
                    .name("Carol White").email("carol@example.com")
                    .password(encoder.encode("password123"))
                    .department("Physics").bio("Quantum physics fan")
                    .role(User.Role.STUDENT).build());

            User dan = userRepo.save(User.builder()
                    .name("Dan Brown").email("dan@example.com")
                    .password(encoder.encode("password123"))
                    .department("Computer Science").bio("Backend developer")
                    .role(User.Role.STUDENT).build());

            // ── Study Groups ─────────────────────────────────────────────────
            StudyGroup g1 = groupRepo.save(StudyGroup.builder()
                    .name("DSA Warriors").subject("Data Structures & Algorithms")
                    .description("Crack DSA problems daily. LeetCode grind together!")
                    .location("Library Room 3").isOnline(false).maxMembers(8)
                    .creator(alice).status(StudyGroup.Status.OPEN).build());

            StudyGroup g2 = groupRepo.save(StudyGroup.builder()
                    .name("ML Study Circle").subject("Machine Learning")
                    .description("Going through Andrew Ng's ML course. Weekly sessions.")
                    .location(null).isOnline(true).maxMembers(12)
                    .creator(bob).status(StudyGroup.Status.OPEN).build());

            StudyGroup g3 = groupRepo.save(StudyGroup.builder()
                    .name("Quantum Physics Club").subject("Quantum Mechanics")
                    .description("Exploring quantum phenomena and problem sets.")
                    .location("Physics Lab B").isOnline(false).maxMembers(6)
                    .creator(carol).status(StudyGroup.Status.OPEN).build());

            // ── Members ──────────────────────────────────────────────────────
            List.of(alice, bob, carol).forEach(u ->
                    memberRepo.save(GroupMember.builder().user(u).group(g1).build()));
            List.of(bob, alice, dan).forEach(u ->
                    memberRepo.save(GroupMember.builder().user(u).group(g2).build()));
            List.of(carol, bob).forEach(u ->
                    memberRepo.save(GroupMember.builder().user(u).group(g3).build()));

            // ── Sessions ─────────────────────────────────────────────────────
            sessionRepo.save(Session.builder()
                    .group(g1).scheduledAt(LocalDateTime.now().plusDays(1).withHour(18))
                    .durationMinutes(90).topic("Trees & Graphs deep dive")
                    .meetLink("https://meet.google.com/abc-def-ghi")
                    .status(Session.Status.UPCOMING).reminderSent(false).build());

            sessionRepo.save(Session.builder()
                    .group(g2).scheduledAt(LocalDateTime.now().plusDays(2).withHour(20))
                    .durationMinutes(60).topic("Linear Regression from scratch")
                    .meetLink("https://zoom.us/j/123456789")
                    .status(Session.Status.UPCOMING).reminderSent(false).build());

            // ── Ratings ──────────────────────────────────────────────────────
            ratingRepo.save(Rating.builder().rater(bob).group(g1).score(5)
                    .comment("Great group! Alice explains things really well.").build());
            ratingRepo.save(Rating.builder().rater(carol).group(g1).score(4)
                    .comment("Very active and helpful members.").build());
            ratingRepo.save(Rating.builder().rater(alice).group(g2).score(5)
                    .comment("Amazing ML discussions every session!").build());

            log.info("=== Demo data seeded successfully ===");
            log.info("Login: alice@example.com / password123");
            log.info("Login: bob@example.com   / password123");
            log.info("Login: carol@example.com / password123");
            log.info("Swagger UI: http://localhost:8989/swagger-ui.html");
            log.info("H2 Console: http://localhost:8989/h2-console");
        };
    }
}
