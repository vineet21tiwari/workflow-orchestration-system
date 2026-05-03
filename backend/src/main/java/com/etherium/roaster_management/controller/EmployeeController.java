package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.enums.Role;
import com.etherium.roaster_management.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name = "Employee Management", description = "APIs for managing employees")
@RestController
@RequestMapping("/v1/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @Operation(summary = "Get all employees with pagination and optional role filter")
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")  // Restrict access to Admins only
    public ResponseEntity<Page<Employee>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(value = "role", required = false) String role) {

        Page<Employee> employees;

        if (role != null && !role.isEmpty()) {
            try {
                Role roleEnum = Role.valueOf(role); // Convert string to Role enum
                employees = employeeService.getEmployeesByRole(page, size, sortBy, roleEnum);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(null); // Return 400 Bad Request for invalid role
            }
        } else {
            employees = employeeService.getAllEmployees(page, size, sortBy);
        }

        return ResponseEntity.ok(employees);
    }



    @Operation(summary = "Get employee by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @Operation(summary = "Update an existing employee")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id, @RequestBody Employee employeeDetails) {
        Employee updatedEmployee = employeeService.updateEmployeeDetails(id, employeeDetails);
        return ResponseEntity.ok(updatedEmployee);
    }

    @Operation(summary = "Delete an employee by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

}
