package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.entity.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {

    // Find all sites for a specific client by client ID
    List<Site> findByClientId(Long clientId);
}
