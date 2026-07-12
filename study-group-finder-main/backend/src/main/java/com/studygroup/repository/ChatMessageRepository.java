package com.studygroup.repository;

import com.studygroup.entity.ChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByGroupIdOrderBySentAtAsc(Long groupId);
    List<ChatMessage> findByGroupIdOrderBySentAtDesc(Long groupId, Pageable pageable);
}
