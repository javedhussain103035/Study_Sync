package com.studygroup.repository;

import com.studygroup.entity.StudyGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {

    List<StudyGroup> findBySubjectContainingIgnoreCase(String subject);

    List<StudyGroup> findByIsOnline(Boolean isOnline);

    List<StudyGroup> findByStatus(StudyGroup.Status status);

    List<StudyGroup> findByCreatorId(Long creatorId);

    @Query("SELECT g FROM StudyGroup g WHERE " +
            "(:subject IS NULL OR LOWER(g.subject) LIKE LOWER(CONCAT('%', :subject, '%'))) AND " +
            "(:isOnline IS NULL OR g.isOnline = :isOnline) AND " +
            "(:status IS NULL OR g.status = :status)")
    List<StudyGroup> searchGroups(@Param("subject") String subject,
                                   @Param("isOnline") Boolean isOnline,
                                   @Param("status") StudyGroup.Status status);

    @Query("SELECT g FROM StudyGroup g LEFT JOIN g.ratings r GROUP BY g ORDER BY AVG(r.score) DESC NULLS LAST")
    List<StudyGroup> findAllOrderByRatingDesc();
}
