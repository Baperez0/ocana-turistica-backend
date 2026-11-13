package com.ocana.turistica.repository;

import com.ocana.turistica.model.VisitedPlace;
import com.ocana.turistica.model.enums.PlaceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VisitedPlaceRepository extends JpaRepository<VisitedPlace, UUID> {

    List<VisitedPlace> findByUserIdOrderByVisitedAtDesc(UUID userId);

    Page<VisitedPlace> findByUserId(UUID userId, Pageable pageable);

    List<VisitedPlace> findByUserIdAndPlaceType(UUID userId, PlaceType placeType);

    Optional<VisitedPlace> findByUserIdAndPlaceTypeAndPlaceId(UUID userId, PlaceType placeType, UUID placeId);

    boolean existsByUserIdAndPlaceTypeAndPlaceId(UUID userId, PlaceType placeType, UUID placeId);

    int countByUserId(UUID userId);
}
