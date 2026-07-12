package com.studygroup;

import com.studygroup.dto.Dto;
import com.studygroup.entity.*;
import com.studygroup.exception.*;
import com.studygroup.repository.*;
import com.studygroup.service.StudyGroupService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudyGroupServiceTest {

    @Mock StudyGroupRepository groupRepo;
    @Mock UserRepository userRepo;
    @Mock GroupMemberRepository memberRepo;
    @Mock RatingRepository ratingRepo;

    @InjectMocks StudyGroupService service;

    private User alice;
    private StudyGroup group;

    @BeforeEach
    void setUp() {
        alice = User.builder().id(1L).name("Alice").email("alice@example.com")
                .role(User.Role.STUDENT).build();
        group = StudyGroup.builder().id(1L).name("DSA Warriors")
                .subject("Algorithms").creator(alice)
                .status(StudyGroup.Status.OPEN).maxMembers(10).build();
    }

    @Test
    void createGroup_shouldSaveAndReturnGroup() {
        Dto.CreateGroup req = new Dto.CreateGroup();
        req.setName("DSA Warriors"); req.setSubject("Algorithms");
        req.setIsOnline(false); req.setMaxMembers(10);

        when(userRepo.findByEmail("alice@example.com")).thenReturn(Optional.of(alice));
        when(groupRepo.save(any())).thenReturn(group);
        when(memberRepo.save(any())).thenReturn(null);
        when(memberRepo.countByGroupId(1L)).thenReturn(1L);
        when(ratingRepo.findAverageScoreByGroupId(1L)).thenReturn(null);

        var result = service.createGroup(req, "alice@example.com");

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("DSA Warriors");
        verify(groupRepo).save(any(StudyGroup.class));
    }

    @Test
    void joinGroup_whenAlreadyMember_shouldThrowBadRequest() {
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));
        when(userRepo.findByEmail("alice@example.com")).thenReturn(Optional.of(alice));
        when(memberRepo.existsByUserIdAndGroupId(1L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.joinGroup(1L, "alice@example.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Already a member");
    }

    @Test
    void joinGroup_whenGroupFull_shouldThrowBadRequest() {
        group.setMaxMembers(1);
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));
        when(userRepo.findByEmail("bob@example.com")).thenReturn(
                Optional.of(User.builder().id(2L).email("bob@example.com").build()));
        when(memberRepo.existsByUserIdAndGroupId(2L, 1L)).thenReturn(false);
        when(memberRepo.countByGroupId(1L)).thenReturn(1L);

        assertThatThrownBy(() -> service.joinGroup(1L, "bob@example.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("full");
    }

    @Test
    void deleteGroup_byNonCreator_shouldThrowUnauthorized() {
        when(groupRepo.findById(1L)).thenReturn(Optional.of(group));

        assertThatThrownBy(() -> service.deleteGroup(1L, "bob@example.com"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void getGroupById_whenNotFound_shouldThrowNotFound() {
        when(groupRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getGroupById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
