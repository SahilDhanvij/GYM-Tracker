package com.gymtracker.dto;

import java.math.BigDecimal;
import java.util.List;

public record LeaderboardResponse(int userRank, BigDecimal userScore, List<LeaderboardEntry> entries) {

    public record LeaderboardEntry(int rank, String username, BigDecimal totalScore) {}
}
