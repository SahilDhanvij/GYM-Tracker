package com.gymtracker.repository;

import com.gymtracker.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    @Query(
            "SELECT DISTINCT e.name FROM Exercise e JOIN e.workout w WHERE w.userId = :userId AND LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<String> findDistinctNamesByUserIdAndNameContaining(@Param("userId") Long userId, @Param("query") String query);
}
