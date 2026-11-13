package com.ocana.turistica.repository;

import com.ocana.turistica.model.Event;
import com.ocana.turistica.model.enums.EventCategory;
import com.ocana.turistica.model.enums.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

    Page<Event> findByStatus(EventStatus status, Pageable pageable);

    Page<Event> findByCategoryAndStatus(EventCategory category, EventStatus status, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status IN (:statuses) AND e.endDate >= :now ORDER BY e.startDate ASC")
    List<Event> findUpcomingEvents(@Param("now") LocalDateTime now, @Param("statuses") List<EventStatus> statuses);

    @EntityGraph(attributePaths = "organizer")
    @Query("SELECT e FROM Event e WHERE e.status IN (:statuses) ORDER BY e.startDate ASC")
    Page<Event> findAllByStatuses(@Param("statuses") List<EventStatus> statuses, Pageable pageable);

    @EntityGraph(attributePaths = "organizer")
    @Query("SELECT e FROM Event e WHERE e.category = :category AND e.status IN (:statuses)")
    Page<Event> findByCategoryAndStatuses(
        @Param("category") EventCategory category,
        @Param("statuses") List<EventStatus> statuses,
        Pageable pageable
    );
}
