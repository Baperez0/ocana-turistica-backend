package com.ocana.turistica.repository;

import com.ocana.turistica.model.SpotImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SpotImageRepository extends JpaRepository<SpotImage, UUID> {

    List<SpotImage> findByTouristSpotIdOrderByDisplayOrderAsc(UUID spotId);

    Optional<SpotImage> findByTouristSpotIdAndIsPrimaryTrue(UUID spotId);

    void deleteByTouristSpotId(UUID spotId);
}
