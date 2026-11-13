package com.ocana.turistica.repository;

import com.ocana.turistica.model.TouristSpot;
import com.ocana.turistica.model.enums.SpotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TouristSpotRepository extends JpaRepository<TouristSpot, UUID> {

    Page<TouristSpot> findByStatus(SpotStatus status, Pageable pageable);

    Page<TouristSpot> findByCategoryIdAndStatus(UUID categoryId, SpotStatus status, Pageable pageable);

    @Query("SELECT t FROM TouristSpot t WHERE t.status = :status AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<TouristSpot> searchByNameOrDescription(@Param("search") String search, @Param("status") SpotStatus status, Pageable pageable);

    @Query("SELECT t FROM TouristSpot t WHERE t.status = :status AND " +
           "t.latitude BETWEEN :minLat AND :maxLat AND " +
           "t.longitude BETWEEN :minLng AND :maxLng")
    List<TouristSpot> findNearbySpots(
        @Param("minLat") Double minLat,
        @Param("maxLat") Double maxLat,
        @Param("minLng") Double minLng,
        @Param("maxLng") Double maxLng,
        @Param("status") SpotStatus status
    );

    Page<TouristSpot> findByIsFeaturedTrueAndStatus(SpotStatus status, Pageable pageable);

    List<TouristSpot> findByIsFeaturedTrueAndStatus(SpotStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from TouristSpot x where x.id = :id")
    Optional<TouristSpot> findWithLockById(@Param("id") UUID id);
}
