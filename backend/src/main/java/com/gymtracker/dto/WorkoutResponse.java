package com.gymtracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record WorkoutResponse(
        Long id,
        String name,
        LocalDateTime performedAt,
        Integer durationMinutes,
        List<ExerciseDto> exercises,
        LocalDateTime createdAt) {}
