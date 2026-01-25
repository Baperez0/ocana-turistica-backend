package com.ocana.turistica.model;

import com.ocana.turistica.model.enums.PlaceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "visited_places", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "place_type", "place_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitedPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "place_type", nullable = false)
    private PlaceType placeType;

    @Column(name = "place_id", nullable = false)
    private UUID placeId;

    @Column(name = "visited_at", nullable = false)
    private LocalDateTime visitedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
