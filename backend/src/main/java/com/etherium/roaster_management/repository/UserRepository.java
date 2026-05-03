package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.User;
import com.etherium.roaster_management.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
}