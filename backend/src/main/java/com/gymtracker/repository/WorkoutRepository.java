package com.gymtracker.repository;

import com.gymtracker.model.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    Page<Workout> findByUserIdOrderByPerformedAtDesc(Long userId, Pageable pageable);

    Optional<Workout> findFirstByUserIdOrderByPerformedAtDesc(Long userId);

    List<Workout> findByUserIdAndPerformedAtAfter(Long userId, LocalDateTime after);

    @Query("SELECT DISTINCT w FROM Workout w LEFT JOIN FETCH w.exercises WHERE w.userId = :userId AND w.performedAt >= :since")
    List<Workout> findByUserIdWithExercisesPerformedSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
