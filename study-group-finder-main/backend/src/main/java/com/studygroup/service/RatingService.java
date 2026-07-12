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
public class RatingService {

    private final RatingRepository ratingRepository;
    private final StudyGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final GroupMemberRepository memberRepository;

    @Transactional
    public Dto.RatingResp createRating(Dto.CreateRating req, String email) {
        User rater = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = groupRepository.findById(req.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        if (!memberRepository.existsByUserIdAndGroupId(rater.getId(), req.getGroupId())) {
            throw new BadRequestException("You must be a member to rate this group");
        }
        if (ratingRepository.existsByRaterIdAndGroupId(rater.getId(), req.getGroupId())) {
            throw new BadRequestException("You have already rated this group");
        }

        Rating rating = Rating.builder()
                .rater(rater)
                .group(group)
                .score(req.getScore())
                .comment(req.getComment())
                .build();
        return (Dto.RatingResp) Dto.RatingResp.from(ratingRepository.save(rating));
    }

    public List<Dto.RatingResp> getRatingsByGroup(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group not found: " + groupId);
        }
        return ratingRepository.findByGroupId(groupId).stream()
                .map(r -> (Dto.RatingResp) Dto.RatingResp.from(r))
                .toList();
    }

    public Double getAverageRating(Long groupId) {
        return ratingRepository.findAverageScoreByGroupId(groupId);
    }
}
