package com.gymtracker.service;

import com.gymtracker.dto.ExerciseDto;
import com.gymtracker.dto.WorkoutRequest;
import com.gymtracker.dto.WorkoutResponse;
import com.gymtracker.model.Exercise;
import com.gymtracker.model.Workout;
import com.gymtracker.repository.ExerciseRepository;
import com.gymtracker.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    @Transactional
    public WorkoutResponse logWorkout(Long userId, WorkoutRequest request) {
        LocalDateTime performedAt = request.getPerformedAt() != null ? request.getPerformedAt() : LocalDateTime.now();
        Workout workout = Workout.builder()
                .userId(userId)
                .name(request.getName())
                .performedAt(performedAt)
                .durationMinutes(request.getDurationMinutes())
                .build();
        List<ExerciseDto> dtos = request.getExercises();
        IntStream.range(0, dtos.size())
                .forEach(i -> {
                    ExerciseDto d = dtos.get(i);
                    BigDecimal oneRm = epleyOneRm(d.weightKg(), d.reps());
                    Exercise ex = Exercise.builder()
                            .workout(workout)
                            .name(d.name())
                            .sets(d.sets())
                            .reps(d.reps())
                            .weightKg(d.weightKg().setScale(2, RoundingMode.HALF_UP))
                            .oneRm(oneRm)
                            .orderIndex(i)
                            .build();
                    workout.getExercises().add(ex);
                });
        workout = workoutRepository.save(workout);
        return toResponse(workout);
    }

    @Transactional(readOnly = true)
    public Page<WorkoutResponse> getWorkouts(Long userId, Pageable pageable) {
        return workoutRepository.findByUserIdOrderByPerformedAtDesc(userId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Optional<WorkoutResponse> getLatestWorkout(Long userId) {
        return workoutRepository.findFirstByUserIdOrderByPerformedAtDesc(userId).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<String> getExerciseSuggestions(Long userId, String query) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) {
            return List.of();
        }
        return exerciseRepository.findDistinctNamesByUserIdAndNameContaining(userId, q);
    }

    private static BigDecimal epleyOneRm(BigDecimal weight, int reps) {
        if (reps <= 0) {
            return weight.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(BigDecimal.valueOf(reps).divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP));
        return weight.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    private WorkoutResponse toResponse(Workout w) {
        List<ExerciseDto> exercises = w.getExercises().stream()
                .sorted(Comparator.comparingInt(Exercise::getOrderIndex))
                .map(e -> new ExerciseDto(
                        e.getId(),
                        e.getName(),
                        e.getSets(),
                        e.getReps(),
                        e.getWeightKg(),
                        e.getOneRm()))
                .toList();
        return new WorkoutResponse(
                w.getId(), w.getName(), w.getPerformedAt(), w.getDurationMinutes(), exercises, w.getCreatedAt());
    }
}
