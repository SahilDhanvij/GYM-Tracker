package com.gymtracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DashboardResponse(
        ScoreResponse hybridScore,
        int rank,
        int totalUsers,
        WorkoutSummary lastWorkout,
        RunSummary lastRun,
        int streakDays) {

    public record WorkoutSummary(Long id, String name, LocalDateTime performedAt) {}

    public record RunSummary(String name, BigDecimal distanceMeters, LocalDateTime startDate) {}
}
