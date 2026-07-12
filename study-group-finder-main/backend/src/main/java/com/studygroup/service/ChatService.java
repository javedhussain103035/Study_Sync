package com.studygroup.service;

import com.studygroup.dto.*;
import com.studygroup.entity.*;
import com.studygroup.exception.*;
import com.studygroup.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final StudyGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final GroupMemberRepository memberRepository;

    @Transactional
    public Dto.ChatResp saveMessage(Dto.ChatReq req) {
        User sender = userRepository.findByEmail(req.getSenderEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = groupRepository.findById(req.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        if (!memberRepository.existsByUserIdAndGroupId(sender.getId(), req.getGroupId())) {
            throw new UnauthorizedException("You are not a member of this group");
        }

        ChatMessage msg = ChatMessage.builder()
                .group(group)
                .sender(sender)
                .content(req.getContent())
                .type(req.getType() != null ? req.getType() : ChatMessage.MessageType.CHAT)
                .build();
        return (Dto.ChatResp) Dto.ChatResp.from(chatMessageRepository.save(msg));
    }

    public List<Dto.ChatResp> getChatHistory(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group not found: " + groupId);
        }
        return chatMessageRepository.findByGroupIdOrderBySentAtAsc(groupId).stream()
                .map(m -> (Dto.ChatResp) Dto.ChatResp.from(m))
                .toList();
    }

    public List<Dto.ChatResp> getRecentMessages(Long groupId, int limit) {
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group not found: " + groupId);
        }
        List<Dto.ChatResp> messages = chatMessageRepository
                .findByGroupIdOrderBySentAtDesc(groupId, PageRequest.of(0, limit))
                .stream().map(m -> (Dto.ChatResp) Dto.ChatResp.from(m))
                .toList();
        // reverse so oldest first
        List<Dto.ChatResp> result = new java.util.ArrayList<>(messages);
        Collections.reverse(result);
        return result;
    }
}
