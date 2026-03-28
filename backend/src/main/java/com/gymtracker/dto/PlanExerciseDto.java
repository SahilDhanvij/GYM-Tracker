package com.gymtracker.dto;

import lombok.Data;

@Data
public class PlanExerciseDto {

    private String name;

    private Integer sets;

    private Integer reps;

    private String notes;
}
