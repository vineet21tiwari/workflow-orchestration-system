package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    Page<Employee> findByRolesIn(Set<Role> roles, Pageable pageable);

    Employee findByEmail(String email);

    Optional<Employee> findById(Long id);

    @Query("SELECT e FROM Employee e WHERE :role MEMBER OF e.roles")
    Page<Employee> findByRolesContaining(@Param("role") Role role,Pageable pageable);
}
