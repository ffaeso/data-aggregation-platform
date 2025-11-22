package com.fd.backend.repository;

import com.fd.backend.entity.Event;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
  /**
   * Find a event by name
   *
   * @param name The event name
   * @return Optional containing event if found
   */
  Optional<Event> findByName(String name);

  /**
   * Check if an event with given name exists
   *
   * @param name The event name
   * @return true if exists, false otherwise
   */
  boolean existsByName(String name);
}
