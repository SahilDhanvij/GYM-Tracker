package com.gymtracker.dto;

import lombok.Data;

import java.util.List;

@Data
public class PlanDayDto {

    private int dayOfWeek;

    private String focus;

    private List<PlanExerciseDto> exercises;
}
