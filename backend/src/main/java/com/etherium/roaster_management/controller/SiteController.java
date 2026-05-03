package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.entity.Site;
import com.etherium.roaster_management.service.SiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sites")
public class SiteController {

    @Autowired
    private SiteService siteService;

    // 1. Admin creates a site for a client
    @PostMapping("/create/{clientId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Site> createSite(@PathVariable Long clientId, @RequestBody Site site) {
        Site createdSite = siteService.createSite(clientId, site);
        return ResponseEntity.ok(createdSite);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void createSite(@PathVariable Long id) {
        siteService.deleteSite(id);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<Page<Site>> getAllSites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Site> sites = siteService.getAllSites(PageRequest.of(page, size));
        return ResponseEntity.ok(sites);
    }

    // Update site
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Site> updateSite(@PathVariable Long id, @RequestBody Site site) {
        Site updatedSite = siteService.updateSite(id, site);
        return ResponseEntity.ok(updatedSite);
    }


}
