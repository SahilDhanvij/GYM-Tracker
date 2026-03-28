package com.gymtracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record StravaSyncResponse(int synced, List<StravaActivityDto> activities) {

    public record StravaActivityDto(
            Long stravaId, String name, BigDecimal distanceMeters, Integer movingTimeSeconds, LocalDateTime startDate) {}
}
