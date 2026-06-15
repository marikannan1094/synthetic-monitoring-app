package com.synthetic.incident.repository;

import com.synthetic.incident.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, String> {

    /**
     * Find active incident for a website (where end_time is null).
     */
    Optional<Incident> findFirstByWebsiteIdAndEndTimeIsNull(Long websiteId);

    /**
     * List all ongoing active incidents.
     */
    List<Incident> findByEndTimeIsNull();

    /**
     * List resolved incidents in reverse chronological order.
     */
    List<Incident> findByEndTimeIsNotNullOrderByStartTimeDesc();
}
