package com.enbraun.assignment.repositories;

import com.enbraun.assignment.entity.Feeds;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedsRepository extends JpaRepository<Feeds, Long> {
//
//    @Query("SELECT new com.enbraun.assignment.dto.FeedsResponseDto(f, " +
//            "CASE " +
//            "   WHEN f.category IS NOT NULL AND u.preferredCategory IS NOT NULL AND f.category = u.preferredCategory AND f.globalScore IS NOT NULL " +
//            "       THEN (f.globalScore * 1.1d) " +
//            "   ELSE f.globalScore " +
//            "END) as userPersonalisedScore " +
//            "FROM Feeds f, Users u " +
//            "WHERE u.id = :userId AND " +
//            "f.region = :region " +
//            "AND (:categories IS NULL OR f.category IN :categories) " +
//            "AND ((:score IS NULL AND :ts IS NULL AND :feedId IS NULL) OR " +
//            "(f.globalScore < :score OR (f.globalScore = :score AND f.createdAt < :ts) OR (f.globalScore = :score AND f.createdAt = :ts AND f.id < :feedId)))" +
//            "ORDER BY " +
//            "CASE " +
//            "    WHEN f.category IS NOT NULL AND u.preferredCategory IS NOT NULL AND f.category = u.preferredCategory AND f.globalScore IS NOT NULL " +
//            "    THEN (f.globalScore * 1.1) " +
//            "    ELSE f.globalScore " +
//            "END desc, " +
//            "f.createdAt desc, f.id desc")
//    Page<FeedsResponseDto> fetchFeedData(Long userId, String region, List<CategoryEnum> categories, Long feedId, Instant ts, Double score, Pageable pageable);
}
