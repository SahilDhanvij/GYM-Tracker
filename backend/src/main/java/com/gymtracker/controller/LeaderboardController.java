package com.gymtracker.controller;

import com.gymtracker.dto.LeaderboardResponse;
import com.gymtracker.service.ScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController extends ApiControllerBase {

    private final ScoreService scoreService;

    @GetMapping
    public LeaderboardResponse leaderboard(Pageable pageable) {
        return scoreService.getLeaderboard(currentUserId(), pageable);
    }
}
