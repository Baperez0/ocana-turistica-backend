package com.ocana.turistica.repository;

import com.ocana.turistica.model.HotelImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HotelImageRepository extends JpaRepository<HotelImage, UUID> {
    List<HotelImage> findByHotelIdOrderByDisplayOrderAsc(UUID hotelId);
}