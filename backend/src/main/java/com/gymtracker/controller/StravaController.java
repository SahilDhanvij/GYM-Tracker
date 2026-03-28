package com.gymtracker.controller;

import com.gymtracker.dto.StravaCallbackRequest;
import com.gymtracker.dto.StravaSyncResponse;
import com.gymtracker.model.StravaActivity;
import com.gymtracker.service.ScoreService;
import com.gymtracker.service.StravaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/strava")
@RequiredArgsConstructor
public class StravaController extends ApiControllerBase {

    private final StravaService stravaService;
    private final ScoreService scoreService;

    @GetMapping("/auth-url")
    public Map<String, String> authUrl() {
        return Map.of("url", stravaService.getAuthUrl(currentUserId()));
    }

    @PostMapping("/callback")
    public Map<String, Object> callback(@Valid @RequestBody StravaCallbackRequest request) {
        return stravaService.exchangeCode(currentUserId(), request.getCode());
    }

    @PostMapping("/sync")
    public ResponseEntity<StravaSyncResponse> sync() {
        Long userId = currentUserId();
        StravaSyncResponse body = stravaService.syncActivities(userId);
        scoreService.recalculate(userId);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/activities")
    public Page<StravaActivity> activities(Pageable pageable) {
        return stravaService.getActivities(currentUserId(), pageable);
    }
}
