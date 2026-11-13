package com.ocana.turistica.service;

import com.ocana.turistica.dto.EventDTO;
import com.ocana.turistica.dto.UserDTO;
import com.ocana.turistica.exception.ResourceNotFoundException;
import com.ocana.turistica.model.Event;
import com.ocana.turistica.model.enums.EventCategory;
import com.ocana.turistica.model.enums.EventStatus;
import com.ocana.turistica.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    private static final List<EventStatus> VISIBLE_STATUSES = Arrays.asList(
        EventStatus.UPCOMING,
        EventStatus.ONGOING
    );

    @Transactional(readOnly = true)
    public Page<EventDTO> getAllEvents(Pageable pageable) {
        Page<Event> events = eventRepository.findAllByStatuses(VISIBLE_STATUSES, pageable);
        return events.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<EventDTO> getEventsByCategory(String categoryStr, Pageable pageable) {
        EventCategory category = EventCategory.valueOf(categoryStr.toUpperCase());
        Page<Event> events = eventRepository.findByCategoryAndStatuses(category, VISIBLE_STATUSES, pageable);
        return events.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public EventDTO getEventById(UUID id) {
        Event event = eventRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
        return convertToDTO(event);
    }

    @Transactional(readOnly = true)
    public List<EventDTO> getUpcomingEvents() {
        List<Event> events = eventRepository.findUpcomingEvents(LocalDateTime.now(), VISIBLE_STATUSES);
        return events.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public EventDTO convertToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setImageUrl(event.getImageUrl());
        dto.setCategory(event.getCategory().name());
        dto.setLocation(event.getLocation());
        dto.setLatitude(event.getLatitude());
        dto.setLongitude(event.getLongitude());
        dto.setStartDate(event.getStartDate());
        dto.setEndDate(event.getEndDate());
        dto.setIsFree(event.getIsFree());
        dto.setPrice(event.getPrice());
        dto.setStatus(event.getStatus().name());
        dto.setCreatedAt(event.getCreatedAt());

        if (event.getOrganizer() != null) {
            UserDTO organizerDTO = new UserDTO();
            organizerDTO.setId(event.getOrganizer().getId());
            organizerDTO.setName(event.getOrganizer().getName());
            organizerDTO.setAvatarUrl(event.getOrganizer().getAvatarUrl());
            dto.setOrganizer(organizerDTO);
        }

        return dto;
    }
}
