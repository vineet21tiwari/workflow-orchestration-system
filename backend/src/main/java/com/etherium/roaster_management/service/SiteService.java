package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Client;
import com.etherium.roaster_management.entity.Site;
import com.etherium.roaster_management.exception.ResourceNotFoundException;
import com.etherium.roaster_management.repository.ClientRepository;
import com.etherium.roaster_management.repository.SiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SiteService {

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private ClientRepository clientRepository;

    // 1. Admin creates a site for a client
    public Site createSite(Long clientId, Site site) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found with ID: " + clientId));

        site.setClient(client);
        return siteRepository.save(site);
    }

    public Void deleteSite(Long id){

        siteRepository.deleteById(id);
        return null;
    }

    // 2. Admin views all sites for a specific client
    public List<Site> getAllSitesForClient(Long clientId) {
        return siteRepository.findByClientId(clientId);
    }

    public Page<Site> getAllSites(Pageable pageable) {
        return siteRepository.findAll(pageable);
    }



    // SiteService
    public Site updateSite(Long id, Site site) {
        Site existingSite = siteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        existingSite.setSiteLocationName(site.getSiteLocationName());
        existingSite.setShortName(site.getShortName());
        // Set other properties as needed
        return siteRepository.save(existingSite);
    }


}
