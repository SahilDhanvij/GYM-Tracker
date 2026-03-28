package com.gymtracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ScoreResponse(
        BigDecimal strengthScore,
        BigDecimal enduranceScore,
        BigDecimal consistencyScore,
        BigDecimal totalScore,
        LocalDate scoredDate) {}
