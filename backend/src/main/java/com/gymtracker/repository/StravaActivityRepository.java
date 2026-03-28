package com.gymtracker.repository;

import com.gymtracker.model.StravaActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StravaActivityRepository extends JpaRepository<StravaActivity, Long> {

    Page<StravaActivity> findByUserIdOrderByStartDateDesc(Long userId, Pageable pageable);

    Optional<StravaActivity> findByStravaId(Long stravaId);

    List<StravaActivity> findByUserIdAndStartDateAfter(Long userId, LocalDateTime after);

    Optional<StravaActivity> findFirstByUserIdAndActivityTypeIgnoreCaseOrderByStartDateDesc(
            Long userId, String activityType);
}
