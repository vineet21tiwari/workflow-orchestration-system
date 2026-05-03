package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.enums.Role;
import com.etherium.roaster_management.repository.AttendanceRepository;
import com.etherium.roaster_management.repository.EmployeeRepository;
import com.etherium.roaster_management.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.HashSet;
import java.util.Set;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    // Find an employee by their ID
    public Employee getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
    }

    // Update employee-specific details
    public Employee updateEmployeeDetails(Long empId, Employee employeeDetails) {
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + empId));

        employee.setFirstName(employeeDetails.getFirstName());
        employee.setMiddleName(employeeDetails.getMiddleName());
        employee.setLastName(employeeDetails.getLastName());
        employee.setMobile(employeeDetails.getMobile());
        employee.setRoasterAccess(employeeDetails.getRoasterAccess());
        employee.setMobileAttendanceAccess(employeeDetails.getMobileAttendanceAccess());
        employee.setEmploymentType(employeeDetails.getEmploymentType());
        employee.setState(employeeDetails.getState());

        employeeRepository.save(employee);
        return employee;
    }



    // Get all employees based on role, with pagination and sorting
    public Page<Employee> getAllEmployeesByRole(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Set<Role> roles = new HashSet<>();
        roles.add(Role.ROLE_EMPLOYEE);
        roles.add(Role.ROLE_CONTRACTOR);
        return employeeRepository.findByRolesIn(roles, pageable);
    }

    public Page<Employee> getAllEmployees(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return employeeRepository.findAll(pageable);
    }

    public Page<Employee> getEmployeesByRole(int page, int size, String sortBy, Role role) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return employeeRepository.findByRolesContaining(role, pageable);
    }

    @Transactional
    public void deleteEmployee(Long employeeId) {
        // First, delete associated attendance records
        attendanceRepository.deleteByEmployeeId(employeeId);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeId));
        employeeRepository.delete(employee);
    }
}
