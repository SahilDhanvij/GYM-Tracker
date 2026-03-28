package com.gymtracker.dto;

import lombok.Data;

@Data
public class PlanGenerateRequest {

    private Integer weeks;

    private Integer daysPerWeek;

    public int getWeeks() {
        return weeks == null ? 1 : Math.max(1, weeks);
    }

    public int getDaysPerWeek() {
        int v = daysPerWeek == null ? 5 : daysPerWeek;
        return Math.max(1, Math.min(7, v));
    }
}
