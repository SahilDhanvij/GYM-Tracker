package com.gymtracker.service;

import com.gymtracker.dto.DashboardResponse;
import com.gymtracker.dto.LeaderboardResponse;
import com.gymtracker.dto.ScoreResponse;
import com.gymtracker.model.Exercise;
import com.gymtracker.model.HybridScore;
import com.gymtracker.model.StravaActivity;
import com.gymtracker.model.User;
import com.gymtracker.model.Workout;
import com.gymtracker.repository.HybridScoreRepository;
import com.gymtracker.repository.StravaActivityRepository;
import com.gymtracker.repository.UserRepository;
import com.gymtracker.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScoreService {

    private static final Map<String, BigDecimal> BENCHMARK_KG = Map.ofEntries(
            Map.entry("bench press", BigDecimal.valueOf(120)),
            Map.entry("squat", BigDecimal.valueOf(160)),
            Map.entry("deadlift", BigDecimal.valueOf(180)),
            Map.entry("ohp", BigDecimal.valueOf(80)),
            Map.entry("overhead press", BigDecimal.valueOf(80)));

    private final HybridScoreRepository hybridScoreRepository;
    private final WorkoutRepository workoutRepository;
    private final StravaActivityRepository stravaActivityRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ScoreResponse getScore(Long userId) {
        return hybridScoreRepository
                .findFirstByUserIdOrderByScoredDateDesc(userId)
                .map(this::toScoreResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No score yet"));
    }

    @Transactional
    public ScoreResponse recalculate(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime since30 = LocalDateTime.now().minusDays(30);
        LocalDateTime since7 = LocalDateTime.now().minusDays(7);

        List<Workout> workouts30 = workoutRepository.findByUserIdWithExercisesPerformedSince(userId, since30);
        List<StravaActivity> strava30 = stravaActivityRepository.findByUserIdAndStartDateAfter(userId, since30);
        List<StravaActivity> strava7 = stravaActivityRepository.findByUserIdAndStartDateAfter(userId, since7);

        BigDecimal strength = computeStrength(workouts30);
        BigDecimal endurance = computeEndurance(strava30, strava7);
        BigDecimal consistency = computeConsistency(userId, since30);
        BigDecimal total = strength
                .multiply(BigDecimal.valueOf(0.5))
                .add(endurance.multiply(BigDecimal.valueOf(0.4)))
                .add(consistency.multiply(BigDecimal.valueOf(0.1)))
                .setScale(2, RoundingMode.HALF_UP);

        HybridScore entity = hybridScoreRepository
                .findByUserIdAndScoredDate(userId, today)
                .orElse(HybridScore.builder().userId(userId).scoredDate(today).build());
        entity.setStrengthScore(strength);
        entity.setEnduranceScore(endurance);
        entity.setConsistencyScore(consistency);
        entity.setTotalScore(total);
        hybridScoreRepository.save(entity);
        return toScoreResponse(entity);
    }

    private ScoreResponse toScoreResponse(HybridScore h) {
        return new ScoreResponse(
                h.getStrengthScore().setScale(2, RoundingMode.HALF_UP),
                h.getEnduranceScore().setScale(2, RoundingMode.HALF_UP),
                h.getConsistencyScore().setScale(2, RoundingMode.HALF_UP),
                h.getTotalScore().setScale(2, RoundingMode.HALF_UP),
                h.getScoredDate());
    }

    private BigDecimal computeStrength(List<Workout> workouts) {
        Map<String, BigDecimal> maxByName = new HashMap<>();
        for (Workout w : workouts) {
            for (Exercise e : w.getExercises()) {
                if (e.getOneRm() == null) {
                    continue;
                }
                maxByName.merge(e.getName(), e.getOneRm(), BigDecimal::max);
            }
        }
        if (maxByName.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        List<Map.Entry<String, BigDecimal>> top = maxByName.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .toList();
        BigDecimal sum = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> e : top) {
            sum = sum.add(normalizeLift(e.getKey(), e.getValue()));
        }
        return sum.divide(BigDecimal.valueOf(top.size()), 2, RoundingMode.HALF_UP).min(BigDecimal.valueOf(100));
    }

    private BigDecimal normalizeLift(String exerciseName, BigDecimal oneRm) {
        String key = exerciseName.toLowerCase(Locale.ROOT).trim();
        BigDecimal bench = BENCHMARK_KG.getOrDefault(key, BigDecimal.valueOf(100));
        BigDecimal ratio = oneRm.divide(bench, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
        return ratio.min(BigDecimal.valueOf(100));
    }

    private BigDecimal computeEndurance(List<StravaActivity> strava30, List<StravaActivity> strava7) {
        List<StravaActivity> runs30 = strava30.stream()
                .filter(a -> a.getActivityType() != null && a.getActivityType().equalsIgnoreCase("Run"))
                .toList();
        Optional<Integer> best5k = runs30.stream()
                .filter(a -> a.getDistanceMeters() != null
                        && a.getDistanceMeters().compareTo(BigDecimal.valueOf(5000)) >= 0)
                .map(StravaActivity::getMovingTimeSeconds)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder());

        BigDecimal base = best5k.map(this::fiveKScore).orElse(BigDecimal.ZERO);

        List<StravaActivity> runs7 = strava7.stream()
                .filter(a -> a.getActivityType() != null && a.getActivityType().equalsIgnoreCase("Run"))
                .toList();
        BigDecimal weekDist = runs7.stream()
                .map(StravaActivity::getDistanceMeters)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal bonus = weekDist
                .divide(BigDecimal.valueOf(10000), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.TEN)
                .min(BigDecimal.TEN);

        return base.add(bonus).min(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal fiveKScore(int seconds) {
        if (seconds <= 1080) {
            return BigDecimal.valueOf(100);
        }
        if (seconds >= 1800) {
            return BigDecimal.ZERO;
        }
        double span = 1800 - 1080;
        double x = 100.0 - (seconds - 1080) * 100.0 / span;
        return BigDecimal.valueOf(x).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal computeConsistency(Long userId, LocalDateTime since30) {
        Set<LocalDate> days = new HashSet<>();
        workoutRepository.findByUserIdAndPerformedAtAfter(userId, since30).stream()
                .map(w -> w.getPerformedAt().toLocalDate())
                .forEach(days::add);
        stravaActivityRepository.findByUserIdAndStartDateAfter(userId, since30).stream()
                .map(StravaActivity::getStartDate)
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .forEach(days::add);
        long distinct = days.size();
        return BigDecimal.valueOf(distinct)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP)
                .min(BigDecimal.valueOf(100));
    }

    @Transactional(readOnly = true)
    public LeaderboardResponse getLeaderboard(Long userId, Pageable pageable) {
        Page<HybridScore> page = hybridScoreRepository.findLatestScoresPerUserOrderByTotalScoreDesc(pageable);
        List<Long> ids = page.getContent().stream().map(HybridScore::getUserId).toList();
        Map<Long, String> names = userRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));

        int offset = pageable.getPageNumber() * pageable.getPageSize();
        List<LeaderboardResponse.LeaderboardEntry> entries = new java.util.ArrayList<>();
        for (int i = 0; i < page.getContent().size(); i++) {
            HybridScore h = page.getContent().get(i);
            entries.add(new LeaderboardResponse.LeaderboardEntry(
                    offset + i + 1,
                    names.getOrDefault(h.getUserId(), "?"),
                    h.getTotalScore().setScale(2, RoundingMode.HALF_UP)));
        }

        int userRank = hybridScoreRepository
                .findUserRankByLatestScore(userId)
                .map(Long::intValue)
                .orElse(0);
        BigDecimal userScore = hybridScoreRepository
                .findFirstByUserIdOrderByScoredDateDesc(userId)
                .map(HybridScore::getTotalScore)
                .map(t -> t.setScale(2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        return new LeaderboardResponse(userRank, userScore, entries);
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        ScoreResponse hybridScore = hybridScoreRepository
                .findFirstByUserIdOrderByScoredDateDesc(userId)
                .map(this::toScoreResponse)
                .orElse(null);

        int rank = hybridScoreRepository.findUserRankByLatestScore(userId).map(Long::intValue).orElse(0);
        int totalUsers = (int) userRepository.count();

        DashboardResponse.WorkoutSummary lastWorkout = workoutRepository
                .findFirstByUserIdOrderByPerformedAtDesc(userId)
                .map(w -> new DashboardResponse.WorkoutSummary(w.getId(), w.getName(), w.getPerformedAt()))
                .orElse(null);

        DashboardResponse.RunSummary lastRun = stravaActivityRepository
                .findFirstByUserIdAndActivityTypeIgnoreCaseOrderByStartDateDesc(userId, "Run")
                .map(a -> new DashboardResponse.RunSummary(a.getName(), a.getDistanceMeters(), a.getStartDate()))
                .orElse(null);

        int streak = computeStreak(userId);

        return new DashboardResponse(hybridScore, rank, totalUsers, lastWorkout, lastRun, streak);
    }

    private int computeStreak(Long userId) {
        LocalDate start = LocalDate.now().minusDays(400);
        LocalDateTime since = start.atStartOfDay();
        Set<LocalDate> active = new HashSet<>();
        workoutRepository.findByUserIdAndPerformedAtAfter(userId, since).stream()
                .map(w -> w.getPerformedAt().toLocalDate())
                .forEach(active::add);
        stravaActivityRepository.findByUserIdAndStartDateAfter(userId, since).stream()
                .map(StravaActivity::getStartDate)
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .forEach(active::add);

        int streak = 0;
        LocalDate d = LocalDate.now();
        while (active.contains(d)) {
            streak++;
            d = d.minusDays(1);
        }
        return streak;
    }
}
