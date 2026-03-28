package com.gymtracker.service;

import com.gymtracker.dto.PlanDayDto;
import com.gymtracker.dto.PlanExerciseDto;
import com.gymtracker.dto.PlanGenerateRequest;
import com.gymtracker.dto.PlanRequest;
import com.gymtracker.dto.PlanResponse;
import com.gymtracker.model.Exercise;
import com.gymtracker.model.PlanDay;
import com.gymtracker.model.PlanExercise;
import com.gymtracker.model.TrainingPlan;
import com.gymtracker.model.Workout;
import com.gymtracker.repository.TrainingPlanRepository;
import com.gymtracker.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final TrainingPlanRepository trainingPlanRepository;
    private final WorkoutRepository workoutRepository;

    @Transactional
    public PlanResponse generatePlan(Long userId, PlanGenerateRequest req) {
        trainingPlanRepository.findByUserIdAndIsActiveTrue(userId).ifPresent(p -> {
            p.setIsActive(false);
            trainingPlanRepository.save(p);
        });

        int daysPerWeek = Math.max(1, Math.min(7, req.getDaysPerWeek()));
        int weeks = Math.max(1, req.getWeeks());

        LinkedHashSet<String> recentNames = new LinkedHashSet<>();
        List<Workout> recent = workoutRepository.findByUserIdOrderByPerformedAtDesc(userId, PageRequest.of(0, 20)).getContent();
        for (Workout w : recent) {
            w.getExercises().stream()
                    .sorted(Comparator.comparingInt(Exercise::getOrderIndex))
                    .map(Exercise::getName)
                    .forEach(recentNames::add);
            if (recentNames.size() >= 8) {
                break;
            }
        }
        if (recentNames.isEmpty()) {
            recentNames.addAll(List.of("Bench Press", "Squat", "Deadlift", "OHP", "Barbell Row"));
        }
        List<String> nameList = new ArrayList<>(recentNames);

        TrainingPlan plan = TrainingPlan.builder()
                .userId(userId)
                .name("Hybrid Training Plan")
                .startDate(LocalDate.now())
                .weeks(weeks)
                .isActive(true)
                .build();

        List<Integer> spread = spreadDaysOfWeek(daysPerWeek);
        for (int i = 0; i < daysPerWeek; i++) {
            int dow = spread.get(i);
            boolean strength = i % 2 == 0;
            PlanDay day = PlanDay.builder()
                    .plan(plan)
                    .dayOfWeek(dow)
                    .focus(strength ? "Strength" : "Cardio")
                    .build();
            int order = 0;
            if (strength) {
                int n = Math.min(4, nameList.size());
                for (int j = 0; j < n; j++) {
                    day.getExercises()
                            .add(PlanExercise.builder()
                                    .planDay(day)
                                    .name(nameList.get(j % nameList.size()))
                                    .sets(3)
                                    .reps(8)
                                    .orderIndex(order++)
                                    .build());
                }
            } else {
                String runName = (i % 4 == 1) ? "Interval Run" : "Easy Run";
                day.getExercises()
                        .add(PlanExercise.builder()
                                .planDay(day)
                                .name(runName)
                                .notes("30–45 min")
                                .orderIndex(order++)
                                .build());
            }
            plan.getDays().add(day);
        }

        plan = trainingPlanRepository.save(plan);
        return toResponse(plan);
    }

    private static List<Integer> spreadDaysOfWeek(int n) {
        if (n == 1) {
            return List.of(0);
        }
        List<Integer> r = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            r.add((int) Math.round(i * 6.0 / (n - 1)));
        }
        return r;
    }

    @Transactional(readOnly = true)
    public Optional<PlanResponse> getActivePlan(Long userId) {
        return trainingPlanRepository.findByUserIdAndIsActiveTrue(userId).map(this::toResponse);
    }

    @Transactional
    public PlanResponse updatePlan(Long userId, Long planId, PlanRequest request) {
        TrainingPlan plan = trainingPlanRepository
                .findByIdAndUserId(planId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        plan.setName(request.getName());
        plan.setWeeks(Math.max(1, request.getWeeks()));
        plan.getDays().clear();
        List<PlanDayDto> dayDtos = request.getDays() != null ? request.getDays() : List.of();
        for (PlanDayDto dd : dayDtos) {
            PlanDay day = PlanDay.builder()
                    .plan(plan)
                    .dayOfWeek(dd.getDayOfWeek())
                    .focus(dd.getFocus())
                    .build();
            List<PlanExerciseDto> exs = dd.getExercises() != null ? dd.getExercises() : List.of();
            IntStream.range(0, exs.size())
                    .forEach(idx -> {
                        PlanExerciseDto pe = exs.get(idx);
                        day.getExercises()
                                .add(PlanExercise.builder()
                                        .planDay(day)
                                        .name(pe.getName())
                                        .sets(pe.getSets())
                                        .reps(pe.getReps())
                                        .notes(pe.getNotes())
                                        .orderIndex(idx)
                                        .build());
                    });
            plan.getDays().add(day);
        }
        plan = trainingPlanRepository.save(plan);
        return toResponse(plan);
    }

    @Transactional
    public void deletePlan(Long userId, Long planId) {
        TrainingPlan plan = trainingPlanRepository
                .findByIdAndUserId(planId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        trainingPlanRepository.delete(plan);
    }

    private PlanResponse toResponse(TrainingPlan plan) {
        List<PlanResponse.PlanDayResponse> days = plan.getDays().stream()
                .sorted(Comparator.comparingInt(PlanDay::getDayOfWeek))
                .map(d -> {
                    List<PlanResponse.PlanExerciseResponse> ex = d.getExercises().stream()
                            .sorted(Comparator.comparingInt(PlanExercise::getOrderIndex))
                            .map(pe -> new PlanResponse.PlanExerciseResponse(
                                    pe.getId(), pe.getName(), pe.getSets(), pe.getReps(), pe.getNotes()))
                            .toList();
                    return new PlanResponse.PlanDayResponse(d.getId(), d.getDayOfWeek(), d.getFocus(), ex);
                })
                .toList();
        return new PlanResponse(
                plan.getId(), plan.getName(), plan.getStartDate(), plan.getWeeks(), plan.isActive(), days);
    }
}
