package com.happenin.backend.repository;

import com.happenin.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    // Get all published events
    List<Event> findByPublishedTrue();

    // Get events created by a particular organizer
    List<Event> findByOrganizerId(Long organizerId);

    // Find an event belonging to a particular organizer
    Optional<Event> findByIdAndOrganizerId(Long id, Long organizerId);
}