package com.studygroup.controller;

import com.studygroup.dto.Dto;
import com.studygroup.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Group chat — REST history + WebSocket real-time")
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    // ── REST: fetch chat history ──────────────────────────────────────────
    @GetMapping("/group/{groupId}")
    @Operation(summary = "Get chat history for a group",
               security = @SecurityRequirement(name = "Bearer Auth"))
    public ResponseEntity<List<Dto.ChatResp>> history(@PathVariable Long groupId,
                                                       @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(
                (List<Dto.ChatResp>)(List<?>) chatService.getRecentMessages(groupId, limit));
    }

    // ── WebSocket: send a message ─────────────────────────────────────────
    // Client sends to: /app/chat.send
    // Server broadcasts to: /topic/group/{groupId}
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload Dto.ChatReq req) {
        Dto.ChatResp saved = (Dto.ChatResp) chatService.saveMessage(req);
        messagingTemplate.convertAndSend("/topic/group/" + req.getGroupId(), saved);
    }

    // ── WebSocket: join notification ──────────────────────────────────────
    // Client sends to: /app/chat.join
    @MessageMapping("/chat.join")
    public void joinGroup(@Payload Dto.ChatReq req) {
        req.setType(com.studygroup.entity.ChatMessage.MessageType.JOIN);
        req.setContent(req.getSenderEmail() + " joined the group");
        Dto.ChatResp saved = (Dto.ChatResp) chatService.saveMessage(req);
        messagingTemplate.convertAndSend("/topic/group/" + req.getGroupId(), saved);
    }

    // ── WebSocket: leave notification ─────────────────────────────────────
    @MessageMapping("/chat.leave")
    public void leaveGroup(@Payload Dto.ChatReq req) {
        req.setType(com.studygroup.entity.ChatMessage.MessageType.LEAVE);
        req.setContent(req.getSenderEmail() + " left the group");
        Dto.ChatResp saved = (Dto.ChatResp) chatService.saveMessage(req);
        messagingTemplate.convertAndSend("/topic/group/" + req.getGroupId(), saved);
    }
}
