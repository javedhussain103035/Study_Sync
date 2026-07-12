package com.studygroup;

import com.studygroup.dto.Dto;
import com.studygroup.entity.*;
import com.studygroup.exception.BadRequestException;
import com.studygroup.repository.*;
import com.studygroup.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock RatingRepository ratingRepo;
    @Mock StudyGroupRepository groupRepo;
    @Mock UserRepository userRepo;
    @Mock GroupMemberRepository memberRepo;
    @InjectMocks RatingService ratingService;

    private User rater;
    private StudyGroup group;

    @BeforeEach
    void setUp() {
        rater = User.builder().id(2L).name("Bob").email("bob@test.com").role(User.Role.STUDENT).build();
        group = StudyGroup.builder().id(1L).name("DSA").subject("Algorithms")
                .creator(User.builder().id(1L).email("alice@test.com").build())
                .status(StudyGroup.Status.OPEN).maxMembers(10).build();
    }

    @Test
    void createRating_notMember_throwsBadRequest() {
        Dto.CreateRating req = new Dto.CreateRating();
        req.setGroupId(1L); req.setScore(5);

        when(userRepo.findByEmail("bob@test.com")).thenReturn(Optional.of(rater));
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepo.existsByUserIdAndGroupId(2L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> ratingService.createRating(req, "bob@test.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("member");
    }

    @Test
    void createRating_alreadyRated_throwsBadRequest() {
        Dto.CreateRating req = new Dto.CreateRating();
        req.setGroupId(1L); req.setScore(4);

        when(userRepo.findByEmail("bob@test.com")).thenReturn(Optional.of(rater));
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepo.existsByUserIdAndGroupId(2L, 1L)).thenReturn(true);
        when(ratingRepo.existsByRaterIdAndGroupId(2L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> ratingService.createRating(req, "bob@test.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already rated");
    }

    @Test
    void createRating_valid_savesAndReturns() {
        Dto.CreateRating req = new Dto.CreateRating();
        req.setGroupId(1L); req.setScore(5); req.setComment("Great!");

        when(userRepo.findByEmail("bob@test.com")).thenReturn(Optional.of(rater));
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepo.existsByUserIdAndGroupId(2L, 1L)).thenReturn(true);
        when(ratingRepo.existsByRaterIdAndGroupId(2L, 1L)).thenReturn(false);

        Rating saved = Rating.builder().id(1L).rater(rater).group(group)
                .score(5).comment("Great!").build();
        when(ratingRepo.save(any())).thenReturn(saved);

        var result = ratingService.createRating(req, "bob@test.com");

        assertThat(result.getScore()).isEqualTo(5);
        assertThat(result.getComment()).isEqualTo("Great!");
        verify(ratingRepo).save(any(Rating.class));
    }
}
