package com.gymtracker.controller;

import com.gymtracker.dto.ScoreResponse;
import com.gymtracker.service.ScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/score")
@RequiredArgsConstructor
public class ScoreController extends ApiControllerBase {

    private final ScoreService scoreService;

    @GetMapping
    public ScoreResponse getScore() {
        return scoreService.getScore(currentUserId());
    }

    @PostMapping("/recalculate")
    public ScoreResponse recalculate() {
        return scoreService.recalculate(currentUserId());
    }
}
