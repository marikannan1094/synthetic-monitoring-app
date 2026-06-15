package com.synthetic.website.repository;

import com.synthetic.website.entity.Website;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebsiteRepository extends JpaRepository<Website, Long> {
    
    /**
     * Retrieve all websites that have monitoring enabled.
     */
    List<Website> findByEnabledTrue();
}
