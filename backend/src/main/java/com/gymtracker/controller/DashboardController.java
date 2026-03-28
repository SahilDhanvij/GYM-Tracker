package com.gymtracker.controller;

import com.gymtracker.dto.DashboardResponse;
import com.gymtracker.service.ScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController extends ApiControllerBase {

    private final ScoreService scoreService;

    @GetMapping
    public DashboardResponse dashboard() {
        return scoreService.getDashboard(currentUserId());
    }
}
