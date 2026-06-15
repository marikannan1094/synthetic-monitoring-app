package com.synthetic.monitoring.repository;

import com.synthetic.monitoring.entity.MonitoringResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MonitoringResultRepository extends JpaRepository<MonitoringResult, Long> {

    /**
     * Get all monitoring results for a website in chronological order.
     */
    List<MonitoringResult> findByWebsiteIdAndTimestampAfterOrderByTimestampAsc(Long websiteId, LocalDateTime timestamp);

    /**
     * Get the most recent monitoring result for a specific website.
     */
    Optional<MonitoringResult> findFirstByWebsiteIdOrderByTimestampDesc(Long websiteId);

    /**
     * Get the latest monitoring results for all websites in a single query.
     */
    @Query("SELECT mr FROM MonitoringResult mr WHERE mr.id IN " +
           "(SELECT MAX(r.id) FROM MonitoringResult r GROUP BY r.websiteId)")
    List<MonitoringResult> findLatestResultsForAllWebsites();

    /**
     * Get metrics (total checks, successful checks, avg response time) for all websites
     * since a specific timestamp.
     */
    @Query("SELECT mr.websiteId, COUNT(mr), SUM(CASE WHEN mr.success = true THEN 1.0 ELSE 0.0 END), AVG(mr.responseTimeMs) " +
           "FROM MonitoringResult mr WHERE mr.timestamp >= :since " +
           "GROUP BY mr.websiteId")
    List<Object[]> findStatsForAllWebsites(@Param("since") LocalDateTime since);
}
