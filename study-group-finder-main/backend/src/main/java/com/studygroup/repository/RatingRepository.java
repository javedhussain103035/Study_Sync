package com.studygroup.repository;

import com.studygroup.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByGroupId(Long groupId);
    Optional<Rating> findByRaterIdAndGroupId(Long raterId, Long groupId);
    boolean existsByRaterIdAndGroupId(Long raterId, Long groupId);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.group.id = :groupId")
    Double findAverageScoreByGroupId(@Param("groupId") Long groupId);
}
