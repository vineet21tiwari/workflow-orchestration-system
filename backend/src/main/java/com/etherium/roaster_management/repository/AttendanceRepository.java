package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.dto.AttendanceReport;
import com.etherium.roaster_management.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeId(Long employeeId);

    Attendance findByEmployeeIdAndDate(Long employeeId, LocalDate date);

    // Check if an attendance record exists for a given employee on a specific date
    boolean existsByEmployeeIdAndDate(Long employeeId, LocalDate date);

    // Find attendance records for an employee between a date range
    List<Attendance> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate startDate, LocalDate endDate);

    List<Attendance> findByDateBetween(LocalDate startDate, LocalDate endDate);

    // Custom query to generate attendance report for a specific employee
    @Query("SELECT new com.etherium.roaster_management.dto.AttendanceReport(" +
            "a.employee.firstName, a.employee.lastName, COUNT(a), " +
            "SUM(CASE WHEN a.status = 'WORKING' THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN a.status = 'NO_SHOW' THEN 1 ELSE 0 END)) " +
            "FROM Attendance a " +
            "WHERE a.employee.id = :employeeId AND a.date BETWEEN :startDate AND :endDate " +
            "GROUP BY a.employee.id")
    AttendanceReport generateAttendanceReport(Long employeeId, LocalDate startDate, LocalDate endDate);

    void deleteByEmployeeId(Long employeeId); // This will delete attendance records linked to the employee ID

    Page<Attendance> findByEmployeeId(Long employeeId, Pageable pageable);

    // Filter by employeeId and check-in time range
    Page<Attendance> findByEmployeeIdAndCheckInTimeBetween(Long employeeId, LocalDateTime start, LocalDateTime end, Pageable pageable);

    // Filter by check-in time range
    Page<Attendance> findByCheckInTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    Page<Attendance> findByEmployeeIdAndCheckInTimeBetweenOrCheckOutTimeBetween(
            Long employeeId, LocalDateTime checkInStart, LocalDateTime checkInEnd,
            LocalDateTime checkOutStart, LocalDateTime checkOutEnd, Pageable pageable);

    Page<Attendance> findByCheckInTimeBetweenOrCheckOutTimeBetween(
            LocalDateTime checkInStart, LocalDateTime checkInEnd,
            LocalDateTime checkOutStart, LocalDateTime checkOutEnd, Pageable pageable);


}
