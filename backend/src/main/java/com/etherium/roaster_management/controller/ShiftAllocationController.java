package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.ShiftAllocation;
import com.etherium.roaster_management.service.ShiftAllocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/shifts")
public class ShiftAllocationController {

    @Autowired
    private ShiftAllocationService shiftAllocationService;

    // 1. Allocate a shift to an employee
    @PostMapping("/allocate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ShiftAllocation> allocateShift(
            @RequestParam Long employeeId,
            @RequestParam Long siteId,
            @RequestParam Long taskId,
            @RequestBody ShiftAllocation shiftAllocationDetails) {

        ShiftAllocation allocatedShift = shiftAllocationService.allocateShift(
                employeeId, siteId, taskId, shiftAllocationDetails);
        return ResponseEntity.ok(allocatedShift);
    }

    // 2. Get available employees for a shift (not on leave or already allocated)
    @GetMapping("/available-employees")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<Employee>> getAvailableEmployees(@RequestParam String startTime, @RequestParam String endTime) {
        List<Employee> availableEmployees = shiftAllocationService.getAvailableEmployeesForShift(startTime, endTime);
        return ResponseEntity.ok(availableEmployees);
    }

    // 3. Get all allocated shifts with filters
    @GetMapping("/allocated")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<List<ShiftAllocation>> getAllocatedShifts(
            @RequestParam(required = false) String shiftStatus,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) OffsetDateTime startDate,
            @RequestParam(required = false) OffsetDateTime endDate,
            @RequestParam(required = false) Long userId) {

        // Convert OffsetDateTime to LocalDateTime
        LocalDateTime startDateTime = startDate != null ? startDate.toLocalDateTime() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.toLocalDateTime() : null;

        List<ShiftAllocation> allocatedShifts = shiftAllocationService.getAllocatedShifts(shiftStatus, siteId, startDateTime, endDateTime,userId);
        return ResponseEntity.ok(allocatedShifts);
    }

    // 4. Update shift details
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ShiftAllocation> updateShift(
            @PathVariable Long id,
            @RequestBody ShiftAllocation shiftAllocationDetails) {
        ShiftAllocation updatedShift = shiftAllocationService.updateShift(id, shiftAllocationDetails);
        return ResponseEntity.ok(updatedShift);
    }

    // 5. Delete a shift
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteShift(@PathVariable Long id) {
        shiftAllocationService.deleteShift(id);
        return ResponseEntity.ok().build();
    }


}
