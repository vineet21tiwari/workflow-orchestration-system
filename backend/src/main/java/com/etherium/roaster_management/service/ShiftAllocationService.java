package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.ShiftAllocation;
import com.etherium.roaster_management.entity.Site;
import com.etherium.roaster_management.entity.Task;
import com.etherium.roaster_management.enums.ShiftStatus;
import com.etherium.roaster_management.exception.ResourceNotFoundException;
import com.etherium.roaster_management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoLocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShiftAllocationService {

    @Autowired
    private ShiftAllocationRepository shiftAllocationRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private TaskRepository taskRepository;

    // 1. Allocate a shift to an employee
    // 1. Allocate a shift to an employee
    public ShiftAllocation allocateShift(Long employeeId, Long siteId, Long taskId, ShiftAllocation shiftAllocationDetails) {

        // 1. Validate the employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));

        // 2. Validate the site exists
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new RuntimeException("Site not found with ID: " + siteId));

        // 3. Validate the task exists (if required)
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with ID: " + taskId));

        // 4. Check if the employee has any overlapping shifts
        LocalDateTime shiftStartTime = shiftAllocationDetails.getStartTime();
        LocalDateTime shiftEndTime = shiftAllocationDetails.getEndTime();

        // 5. Create the shift allocation
        ShiftAllocation shiftAllocation = new ShiftAllocation();
        shiftAllocation.setEmployee(employee);
        shiftAllocation.setSite(site);
        shiftAllocation.setTask(task);
        shiftAllocation.setStartTime(shiftStartTime);
        shiftAllocation.setEndTime(shiftEndTime);
        shiftAllocation.setBreakTime(shiftAllocationDetails.getBreakTime());
        shiftAllocation.setStatus(shiftAllocationDetails.getStatus());
        shiftAllocation.setShiftType(shiftAllocationDetails.getShiftType());
        shiftAllocation.setPublished(shiftAllocationDetails.getPublished());

        // 6. Save and return the allocated shift
        return shiftAllocationRepository.save(shiftAllocation);
    }

    // 2. Get available employees for a shift (not on leave or already allocated
    public List<Employee> getAvailableEmployeesForShift(String startTime, String endTime) {
        // Parse the start and end time into LocalDateTime using ISO-8601 format
        final LocalDateTime shiftStartTime; // Declare as final
        final LocalDateTime shiftEndTime;   // Declare as final

        try {
            if (startTime != null && !startTime.isEmpty()) {
                shiftStartTime = LocalDateTime.parse(startTime, DateTimeFormatter.ISO_DATE_TIME);
            } else {
                throw new IllegalArgumentException("Start time must be provided.");
            }

            if (endTime != null && !endTime.isEmpty()) {
                shiftEndTime = LocalDateTime.parse(endTime, DateTimeFormatter.ISO_DATE_TIME);
            } else {
                throw new IllegalArgumentException("End time must be provided.");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date-time format for startTime or endTime.", e);
        }

        // Fetch all employees
        List<Employee> allEmployees = employeeRepository.findAll();

        // Find employees already allocated or on leave during the shift time
        List<Employee> unavailableEmployees = shiftAllocationRepository.findAll().stream()
                .filter(shift ->
                        shift.getStartTime().isBefore(shiftEndTime) &&
                                shift.getEndTime().isAfter(shiftStartTime))
                .map(ShiftAllocation::getEmployee)
                .collect(Collectors.toList());

        // Filter and return available employees
        return allEmployees.stream()
                .filter(emp -> !unavailableEmployees.contains(emp))
                .collect(Collectors.toList());
    }

    public List<ShiftAllocation> getAllocatedShifts(String shiftStatus, Long siteId, LocalDateTime startDate, LocalDateTime endDate, Long userId) {
        // 1. Validate the employee exists
        if (userId != null) {
            Employee employee = employeeRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + userId));

            // 2. Get all shift allocations for the employee
            List<ShiftAllocation> shiftAllocations = employee.getShiftAllocations();

            // 3. Apply filtering using streams
            return shiftAllocations.stream()
                    .filter(shift -> {
                        // Filter by start and end date range
                        if (startDate != null && endDate != null) {
                            return !shift.getStartTime().isBefore(startDate) && !shift.getEndTime().isAfter(endDate);
                        }
                        // If no date range is provided, return true for all
                        return true;
                    })
                    .collect(Collectors.toList());
        } else {
            // Existing logic if userId is not provided
            if (startDate != null && endDate != null) {
                return shiftAllocationRepository.findByStartTimeBetween(startDate, endDate);
            } else if (shiftStatus != null && !shiftStatus.isEmpty() && siteId != null) {
                return shiftAllocationRepository.findByStatusAndSiteId(String.valueOf(ShiftStatus.valueOf(shiftStatus)), siteId);
            } else if (shiftStatus != null && !shiftStatus.isEmpty()) {
                return shiftAllocationRepository.findByStatus(ShiftStatus.valueOf(shiftStatus));
            } else if (siteId != null) {
                return shiftAllocationRepository.findBySiteId(siteId);
            }
            return shiftAllocationRepository.findAll();
        }
    }


    public ShiftAllocation updateShift(Long id, ShiftAllocation shiftAllocationDetails) {
        ShiftAllocation shiftAllocation = shiftAllocationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));

        shiftAllocation.setEmployee(shiftAllocationDetails.getEmployee());
        shiftAllocation.setSite(shiftAllocationDetails.getSite());
        shiftAllocation.setTask(shiftAllocationDetails.getTask());
        shiftAllocation.setStartTime(shiftAllocationDetails.getStartTime());
        shiftAllocation.setEndTime(shiftAllocationDetails.getEndTime());
        shiftAllocation.setBreakTime(shiftAllocationDetails.getBreakTime());
        shiftAllocation.setStatus(shiftAllocationDetails.getStatus());
        shiftAllocation.setShiftType(shiftAllocationDetails.getShiftType());
        shiftAllocation.setPublished(shiftAllocationDetails.getPublished());

        return shiftAllocationRepository.save(shiftAllocation);
    }

    public void deleteShift(Long id) {
        ShiftAllocation shiftAllocation = shiftAllocationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));
        shiftAllocationRepository.delete(shiftAllocation);
    }

}
