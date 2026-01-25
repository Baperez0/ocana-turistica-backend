package com.ocana.turistica.repository;

import com.ocana.turistica.model.RestaurantImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RestaurantImageRepository extends JpaRepository<RestaurantImage, UUID> {
    List<RestaurantImage> findByRestaurantIdOrderByDisplayOrderAsc(UUID restaurantId);
}