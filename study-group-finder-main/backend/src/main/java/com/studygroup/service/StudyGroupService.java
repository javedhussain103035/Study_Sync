package com.studygroup.service;

import com.studygroup.dto.*;
import com.studygroup.entity.*;
import com.studygroup.exception.*;
import com.studygroup.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyGroupService {

    private final StudyGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final GroupMemberRepository memberRepository;
    private final RatingRepository ratingRepository;

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private StudyGroup getGroup(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + id));
    }

    private Dto.Group toDto(StudyGroup g) {
        long count = memberRepository.countByGroupId(g.getId());
        Double avg = ratingRepository.findAverageScoreByGroupId(g.getId());
        return Dto.Group.from(g, count, avg);
    }

    @Transactional
    public Dto.Group createGroup(Dto.CreateGroup req, String creatorEmail) {
        User creator = getUser(creatorEmail);
        StudyGroup group = StudyGroup.builder()
                .name(req.getName())
                .subject(req.getSubject())
                .description(req.getDescription())
                .location(req.getLocation())
                .isOnline(req.getIsOnline())
                .maxMembers(req.getMaxMembers())
                .creator(creator)
                .status(StudyGroup.Status.OPEN)
                .build();
        group = groupRepository.save(group);
        // creator auto-joins
        GroupMember m = GroupMember.builder().user(creator).group(group).build();
        memberRepository.save(m);
        return toDto(group);
    }

    public List<Dto.Group> searchGroups(String subject, Boolean isOnline, String status) {
        StudyGroup.Status st = status != null ? StudyGroup.Status.valueOf(status.toUpperCase()) : null;
        return groupRepository.searchGroups(subject, isOnline, st)
                .stream().map(this::toDto).toList();
    }

    public List<Dto.Group> getLeaderboard() {
        return groupRepository.findAllOrderByRatingDesc()
                .stream().map(this::toDto).toList();
    }

    public Dto.Group getGroupById(Long id) {
        return toDto(getGroup(id));
    }

    @Transactional
    public Dto.Group updateGroup(Long id, Dto.CreateGroup req, String email) {
        StudyGroup group = getGroup(id);
        if (!group.getCreator().getEmail().equals(email)) {
            throw new UnauthorizedException("Only the creator can update this group");
        }
        group.setName(req.getName());
        group.setSubject(req.getSubject());
        group.setDescription(req.getDescription());
        group.setLocation(req.getLocation());
        group.setIsOnline(req.getIsOnline());
        group.setMaxMembers(req.getMaxMembers());
        return toDto(groupRepository.save(group));
    }

    @Transactional
    public void deleteGroup(Long id, String email) {
        StudyGroup group = getGroup(id);
        if (!group.getCreator().getEmail().equals(email)) {
            throw new UnauthorizedException("Only the creator can delete this group");
        }
        groupRepository.delete(group);
    }

    @Transactional
    public String joinGroup(Long groupId, String email) {
        StudyGroup group = getGroup(groupId);
        User user = getUser(email);
        if (memberRepository.existsByUserIdAndGroupId(user.getId(), groupId)) {
            throw new BadRequestException("Already a member of this group");
        }
        if (group.getStatus() != StudyGroup.Status.OPEN) {
            throw new BadRequestException("Group is not open for joining");
        }
        long count = memberRepository.countByGroupId(groupId);
        if (count >= group.getMaxMembers()) {
            group.setStatus(StudyGroup.Status.FULL);
            groupRepository.save(group);
            throw new BadRequestException("Group is full");
        }
        memberRepository.save(GroupMember.builder().user(user).group(group).build());
        long newCount = memberRepository.countByGroupId(groupId);
        if (newCount >= group.getMaxMembers()) {
            group.setStatus(StudyGroup.Status.FULL);
            groupRepository.save(group);
        }
        return "Joined group successfully";
    }

    @Transactional
    public String leaveGroup(Long groupId, String email) {
        User user = getUser(email);
        StudyGroup group = getGroup(groupId);
        if (group.getCreator().getEmail().equals(email)) {
            throw new BadRequestException("Creator cannot leave the group — delete it instead");
        }
        if (!memberRepository.existsByUserIdAndGroupId(user.getId(), groupId)) {
            throw new BadRequestException("Not a member of this group");
        }
        memberRepository.deleteByUserIdAndGroupId(user.getId(), groupId);
        if (group.getStatus() == StudyGroup.Status.FULL) {
            group.setStatus(StudyGroup.Status.OPEN);
            groupRepository.save(group);
        }
        return "Left group successfully";
    }

    public List<Dto.UserResp> getMembers(Long groupId) {
        getGroup(groupId);
        return memberRepository.findByGroupId(groupId).stream()
                .map(m -> (Dto.UserResp) Dto.UserResp.from(m.getUser()))
                .toList();
    }

    public List<Dto.Group> getMyGroups(String email) {
        User user = getUser(email);
        return memberRepository.findByUserId(user.getId()).stream()
                .map(m -> toDto(m.getGroup()))
                .toList();
    }
}
