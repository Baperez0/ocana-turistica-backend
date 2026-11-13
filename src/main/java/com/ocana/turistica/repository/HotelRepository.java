package com.ocana.turistica.repository;

import com.ocana.turistica.model.Hotel;
import com.ocana.turistica.model.enums.HotelPriceRange;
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
public interface HotelRepository extends JpaRepository<Hotel, UUID> {

    Page<Hotel> findByIsActiveTrue(Pageable pageable);

    Page<Hotel> findByStarsAndIsActiveTrue(Integer stars, Pageable pageable);

    Page<Hotel> findByPriceRangeAndIsActiveTrue(HotelPriceRange priceRange, Pageable pageable);

    Page<Hotel> findByStarsAndPriceRangeAndIsActiveTrue(Integer stars, HotelPriceRange priceRange, Pageable pageable);

    @Query("SELECT h FROM Hotel h WHERE h.isActive = true AND " +
           "(LOWER(h.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(h.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Hotel> search(@Param("search") String search, Pageable pageable);

    @Query("SELECT h FROM Hotel h WHERE h.isActive = true AND " +
           "h.latitude BETWEEN :minLat AND :maxLat AND " +
           "h.longitude BETWEEN :minLng AND :maxLng")
    List<Hotel> findNearbyHotels(
        @Param("minLat") Double minLat,
        @Param("maxLat") Double maxLat,
        @Param("minLng") Double minLng,
        @Param("maxLng") Double maxLng
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from Hotel x where x.id = :id")
    Optional<Hotel> findWithLockById(@Param("id") UUID id);
}
