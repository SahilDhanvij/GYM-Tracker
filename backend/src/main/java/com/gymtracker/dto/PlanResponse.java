package com.gymtracker.dto;

import java.time.LocalDate;
import java.util.List;

public record PlanResponse(
        Long id,
        String name,
        LocalDate startDate,
        int weeks,
        boolean active,
        List<PlanDayResponse> days) {

    public record PlanDayResponse(Long id, int dayOfWeek, String focus, List<PlanExerciseResponse> exercises) {}

    public record PlanExerciseResponse(Long id, String name, Integer sets, Integer reps, String notes) {}
}
