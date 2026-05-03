package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.dto.AttendanceOverview;
import com.etherium.roaster_management.entity.ShiftAllocation;
import com.etherium.roaster_management.enums.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface ShiftAllocationRepository extends JpaRepository<ShiftAllocation, Long> {

    List<ShiftAllocation> findByStatus(ShiftStatus status);

    // Count the number of shifts by status (e.g., TENTATIVE, OPEN, NO_SHOW, etc.)
    Integer countByStatus(ShiftStatus status);

    List<ShiftAllocation> findByStatusAndPublished(ShiftStatus status, boolean published);

    @Query("SELECT new com.etherium.roaster_management.dto.AttendanceOverview(" +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.WORKING THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.NO_SHOW THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.LATE_ARRIVAL THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.EARLY_LEAVE THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.MISSING_CLOCK_OUT THEN 1 ELSE 0 END)) " +
            "FROM ShiftAllocation s WHERE s.startTime >= :startDate AND s.endTime <= :endDate")
    AttendanceOverview getAttendanceOverview(LocalDateTime startDate, LocalDateTime endDate);


    @Query("SELECT new com.etherium.roaster_management.dto.AttendanceOverview(" +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.WORKING THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.NO_SHOW THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.LATE_ARRIVAL THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.EARLY_LEAVE THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN s.status = com.etherium.roaster_management.enums.ShiftStatus.MISSING_CLOCK_OUT THEN 1 ELSE 0 END)) " +
            "FROM ShiftAllocation s WHERE s.startTime >= :startDate AND s.endTime <= :endDate AND s.employee.id = :userId")
    AttendanceOverview getAttendanceOverviewByUser(LocalDateTime startDate, LocalDateTime endDate, Long userId);


    List<ShiftAllocation> findByStatus(String status);

    List<ShiftAllocation> findBySiteId(Long siteId);

    List<ShiftAllocation> findByStatusAndSiteId(String status, Long siteId);

    // Method to find by start date and end date (optional)
    List<ShiftAllocation> findByStartTimeBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<ShiftAllocation> findByEmployeeId(Long employeeId);

    List<ShiftAllocation> findByEmployeeIdAndStartTimeBetween(Long employeeId, LocalDateTime startDate, LocalDateTime endDate);

    List<ShiftAllocation> findByEmployeeIdAndStatus(Long employeeId, ShiftStatus status);

    List<ShiftAllocation> findByEmployeeIdAndSiteId(Long employeeId, Long siteId);

    List<ShiftAllocation> findByEmployeeIdAndStatusAndSiteId(Long employeeId, ShiftStatus status, Long siteId);

    List<ShiftAllocation> findAllByEndTimeBeforeAndStatusNot(LocalDateTime endTime, ShiftStatus status);

}
