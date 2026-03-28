package com.gymtracker.dto;

import java.math.BigDecimal;

public record ExerciseDto(Long id, String name, int sets, int reps, BigDecimal weightKg, BigDecimal oneRm) {}
