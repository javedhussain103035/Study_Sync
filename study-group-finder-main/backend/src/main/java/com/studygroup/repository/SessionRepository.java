package com.studygroup.repository;

import com.studygroup.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByGroupId(Long groupId);
    List<Session> findByStatusAndReminderSentFalseAndScheduledAtBetween(
            Session.Status status, LocalDateTime from, LocalDateTime to);
    List<Session> findByGroupIdAndStatus(Long groupId, Session.Status status);
}
