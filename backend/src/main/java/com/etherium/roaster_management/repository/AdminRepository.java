package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByEmail(String adminEmail);
    // You can define additional query methods here if needed
}
