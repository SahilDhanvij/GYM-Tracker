package com.gymtracker.controller;

import com.gymtracker.dto.WorkoutRequest;
import com.gymtracker.dto.WorkoutResponse;
import com.gymtracker.service.ScoreService;
import com.gymtracker.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workouts")
@RequiredArgsConstructor
public class WorkoutController extends ApiControllerBase {

    private final WorkoutService workoutService;
    private final ScoreService scoreService;

    @PostMapping
    public ResponseEntity<WorkoutResponse> logWorkout(@Valid @RequestBody WorkoutRequest request) {
        Long userId = currentUserId();
        WorkoutResponse body = workoutService.logWorkout(userId, request);
        scoreService.recalculate(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping
    public Page<WorkoutResponse> getWorkouts(Pageable pageable) {
        return workoutService.getWorkouts(currentUserId(), pageable);
    }

    @GetMapping("/latest")
    public ResponseEntity<WorkoutResponse> getLatest() {
        return workoutService
                .getLatestWorkout(currentUserId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/exercises/suggestions")
    public List<String> suggestions(
            @RequestParam(value = "q", required = false, defaultValue = "") String q) {
        return workoutService.getExerciseSuggestions(currentUserId(), q);
    }
}
