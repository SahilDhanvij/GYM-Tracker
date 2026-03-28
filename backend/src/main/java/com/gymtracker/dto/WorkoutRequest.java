package com.gymtracker.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkoutRequest {

    @NotBlank
    private String name;

    private LocalDateTime performedAt;

    private Integer durationMinutes;

    @NotEmpty
    @Valid
    private List<ExerciseDto> exercises;
}
