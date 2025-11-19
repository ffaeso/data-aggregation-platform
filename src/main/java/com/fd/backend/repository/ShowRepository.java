package com.fd.backend.repository;

import com.fd.backend.entity.Show;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
  /**
   * Find a show by name
   *
   * @param name The show name
   * @return Optional containing show if found
   */
  Optional<Show> findByName(String name);

  /**
   * Check if a show with given name exists
   *
   * @param name The show name
   * @return true if exists, false otherwise
   */
  boolean existsByName(String name);
}
