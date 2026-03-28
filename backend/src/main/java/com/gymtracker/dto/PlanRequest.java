package com.gymtracker.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class PlanRequest {

    @NotBlank
    private String name;

    private int weeks;

    @Valid
    private List<PlanDayDto> days;
}
