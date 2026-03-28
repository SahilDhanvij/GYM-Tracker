package com.gymtracker.repository;

import com.gymtracker.model.TrainingPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainingPlanRepository extends JpaRepository<TrainingPlan, Long> {

    Optional<TrainingPlan> findByUserIdAndIsActiveTrue(Long userId);

    Optional<TrainingPlan> findByIdAndUserId(Long id, Long userId);
}
