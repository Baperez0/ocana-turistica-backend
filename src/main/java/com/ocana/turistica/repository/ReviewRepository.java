package com.ocana.turistica.repository;

import com.ocana.turistica.model.Review;
import com.ocana.turistica.model.enums.ReviewableType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    @EntityGraph(attributePaths = "user")
    Page<Review> findByReviewableTypeAndReviewableId(
            ReviewableType reviewableType,
            UUID reviewableId,
            Pageable pageable
    );

    Page<Review> findByUserId(UUID userId, Pageable pageable);

    // Agregar estos métodos nuevos
    List<Review> findByUserIdOrderByCreatedAtDesc(UUID userId);

    int countByUserId(UUID userId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.reviewableType = :type AND r.reviewableId = :id")
    BigDecimal calculateAverageRating(@Param("type") ReviewableType type, @Param("id") UUID id);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.reviewableType = :type AND r.reviewableId = :id")
    Integer countByReviewableTypeAndReviewableId(@Param("type") ReviewableType type, @Param("id") UUID id);

    boolean existsByUserIdAndReviewableTypeAndReviewableId(UUID userId, ReviewableType type, UUID reviewableId);
}