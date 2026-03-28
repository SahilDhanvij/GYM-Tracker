package com.gymtracker.repository;

import com.gymtracker.model.HybridScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface HybridScoreRepository extends JpaRepository<HybridScore, Long> {

    Optional<HybridScore> findFirstByUserIdOrderByScoredDateDesc(Long userId);

    Optional<HybridScore> findByUserIdAndScoredDate(Long userId, LocalDate date);

    @Query(
            "SELECT h FROM HybridScore h WHERE h.scoredDate = (SELECT MAX(h2.scoredDate) FROM HybridScore h2 WHERE h2.userId = h.userId) ORDER BY h.totalScore DESC")
    Page<HybridScore> findLatestScoresPerUserOrderByTotalScoreDesc(Pageable pageable);

    @Query(
            value =
                    """
                    WITH latest AS (
                        SELECT DISTINCT ON (user_id) user_id, total_score
                        FROM hybrid_scores
                        ORDER BY user_id, scored_date DESC
                    ),
                    ranked AS (
                        SELECT user_id, total_score, ROW_NUMBER() OVER (ORDER BY total_score DESC) AS rnk
                        FROM latest
                    )
                    SELECT rnk FROM ranked WHERE user_id = :userId
                    """,
            nativeQuery = true)
    Optional<Long> findUserRankByLatestScore(@Param("userId") Long userId);

    @Query(
            value =
                    """
                    WITH latest AS (
                        SELECT DISTINCT ON (user_id) user_id, total_score
                        FROM hybrid_scores
                        ORDER BY user_id, scored_date DESC
                    )
                    SELECT COUNT(*) FROM latest
                    """,
            nativeQuery = true)
    long countUsersWithLatestScore();
}
