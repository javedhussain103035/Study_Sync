package com.studygroup.service;

import com.studygroup.dto.*;
import com.studygroup.entity.*;
import com.studygroup.exception.*;
import com.studygroup.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {

    private final SessionRepository sessionRepository;
    private final StudyGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    private StudyGroup getGroup(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + id));
    }

    @Transactional
    public Dto.SessionResp createSession(Dto.CreateSession req, String email) {
        StudyGroup group = getGroup(req.getGroupId());
        if (!group.getCreator().getEmail().equals(email)) {
            throw new UnauthorizedException("Only the group creator can schedule sessions");
        }
        if (req.getScheduledAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Session time must be in the future");
        }
        Session session = Session.builder()
                .group(group)
                .scheduledAt(req.getScheduledAt())
                .durationMinutes(req.getDurationMinutes())
                .topic(req.getTopic())
                .meetLink(req.getMeetLink())
                .status(Session.Status.UPCOMING)
                .reminderSent(false)
                .build();
        return (Dto.SessionResp) Dto.SessionResp.from(sessionRepository.save(session));
    }

    public List<Dto.SessionResp> getSessionsByGroup(Long groupId) {
        getGroup(groupId);
        return sessionRepository.findByGroupId(groupId).stream()
                .map(s -> (Dto.SessionResp) Dto.SessionResp.from(s))
                .toList();
    }

    @Transactional
    public Dto.SessionResp cancelSession(Long sessionId, String email) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        if (!session.getGroup().getCreator().getEmail().equals(email)) {
            throw new UnauthorizedException("Only the group creator can cancel sessions");
        }
        session.setStatus(Session.Status.CANCELLED);
        return (Dto.SessionResp) Dto.SessionResp.from(sessionRepository.save(session));
    }

    // ── Scheduled: every 15 minutes, send reminders for sessions in next 1 hour ──
    @Scheduled(fixedRate = 900000)
    @Transactional
    public void sendSessionReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in60 = now.plusMinutes(60);
        List<Session> upcoming = sessionRepository
                .findByStatusAndReminderSentFalseAndScheduledAtBetween(
                        Session.Status.UPCOMING, now, in60);

        for (Session session : upcoming) {
            List<GroupMember> members = memberRepository.findByGroupId(session.getGroup().getId());
            for (GroupMember gm : members) {
                sendReminderEmail(gm.getUser(), session);
            }
            session.setReminderSent(true);
            sessionRepository.save(session);
            log.info("Reminders sent for session {} — group {}", session.getId(), session.getGroup().getName());
        }
    }

    // ── Scheduled: every hour, mark past sessions as COMPLETED ──
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void markCompletedSessions() {
        LocalDateTime now = LocalDateTime.now();
        List<Session> sessions = sessionRepository.findByGroupIdAndStatus(0L, Session.Status.UPCOMING);
        // fallback: just update all overdue upcoming sessions
        sessionRepository.findAll().stream()
                .filter(s -> s.getStatus() == Session.Status.UPCOMING &&
                             s.getScheduledAt().plusMinutes(s.getDurationMinutes()).isBefore(now))
                .forEach(s -> {
                    s.setStatus(Session.Status.COMPLETED);
                    sessionRepository.save(s);
                });
    }

    private void sendReminderEmail(User user, Session session) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(user.getEmail());
            msg.setSubject("Study session reminder: " + session.getGroup().getName());
            msg.setText(String.format(
                    "Hi %s,\n\nYour study group '%s' has a session starting soon!\n\n" +
                    "Topic: %s\nTime: %s\nDuration: %d minutes\n%s\n\nGood luck!\n\nStudy Group Finder",
                    user.getName(),
                    session.getGroup().getName(),
                    session.getTopic() != null ? session.getTopic() : "General study",
                    session.getScheduledAt(),
                    session.getDurationMinutes(),
                    session.getMeetLink() != null ? "Join here: " + session.getMeetLink() : ""
            ));
            mailSender.send(msg);
        } catch (Exception e) {
            log.warn("Failed to send reminder email to {}: {}", user.getEmail(), e.getMessage());
        }
    }
}
