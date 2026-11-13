package com.ocana.turistica.repository;

import com.ocana.turistica.model.Restaurant;
import com.ocana.turistica.model.enums.RestaurantPriceRange;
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
public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    Page<Restaurant> findByIsActiveTrue(Pageable pageable);

    Page<Restaurant> findByCuisineTypeAndIsActiveTrue(String cuisineType, Pageable pageable);

    Page<Restaurant> findByPriceRangeAndIsActiveTrue(RestaurantPriceRange priceRange, Pageable pageable);

    Page<Restaurant> findByCuisineTypeAndPriceRangeAndIsActiveTrue(String cuisineType, RestaurantPriceRange priceRange, Pageable pageable);

    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND " +
           "(LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Restaurant> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND " +
           "r.latitude BETWEEN :minLat AND :maxLat AND " +
           "r.longitude BETWEEN :minLng AND :maxLng")
    List<Restaurant> findNearbyRestaurants(
        @Param("minLat") Double minLat,
        @Param("maxLat") Double maxLat,
        @Param("minLng") Double minLng,
        @Param("maxLng") Double maxLng
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from Restaurant x where x.id = :id")
    Optional<Restaurant> findWithLockById(@Param("id") UUID id);
}
