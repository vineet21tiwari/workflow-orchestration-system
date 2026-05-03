package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Attendance;
import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.ShiftAllocation;
import com.etherium.roaster_management.enums.AttendanceStatus;
import com.etherium.roaster_management.enums.ShiftStatus;
import com.etherium.roaster_management.repository.AttendanceRepository;
import com.etherium.roaster_management.repository.EmployeeRepository;
import com.etherium.roaster_management.repository.ShiftAllocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ShiftAllocationRepository shiftAllocationRepository;

    @Autowired
    private CurrencyConversionService currencyConversionService;

    // 1. Employee check-in
    public Attendance employeeCheckIn(Long employeeId, Long shiftId, LocalDateTime checkInTime) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        ShiftAllocation shift = shiftAllocationRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift allocation not found"));

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setDate(checkInTime.toLocalDate());
        attendance.setCheckInTime(checkInTime);
        attendance.setStatus(AttendanceStatus.WORKING);  // Mark initially as late arrival


        if (checkInTime.isAfter(shift.getEndTime())) {
            shift.setStatus(ShiftStatus.MISSING_CLOCK_OUT);
            attendance.setStatus(AttendanceStatus.MISSING_CLOCK_OUT);// Mark shift as tentative if check-in is late
        }
        // If check-in time is more than 30 minutes late
        else if (checkInTime.isAfter(shift.getStartTime().plusMinutes(30))) {
            shift.setStatus(ShiftStatus.LATE_ARRIVAL);  // Mark shift as tentative if check-in is late
            attendance.setStatus(AttendanceStatus.LATE_ARRIVAL);
        }
        else if(checkInTime.isAfter(shift.getStartTime()))
            shift.setStatus(ShiftStatus.WORKING);

        Attendance attendance1 = attendanceRepository.save(attendance);
        shift.setAttendanceId(attendance1.getId());
        shiftAllocationRepository.save(shift);
        return attendance1;
    }

    public Attendance employeeCheckOut(Long attendanceId, Long shiftId, LocalDateTime checkOutTime) {
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new RuntimeException("Check-in is not done"));

        ShiftAllocation shift = shiftAllocationRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift allocation not found"));

        Employee employee = shift.getEmployee();

        // Adjust check-in and check-out times to fit within shift start and end times
        LocalDateTime adjustedCheckInTime = attendance.getCheckInTime().isBefore(shift.getStartTime())
                ? shift.getStartTime()
                : attendance.getCheckInTime();

        LocalDateTime adjustedCheckOutTime = checkOutTime.isAfter(shift.getEndTime())
                ? shift.getEndTime()
                : checkOutTime;

        // Calculate working hours
        long totalSecondsWorked = Duration.between(adjustedCheckInTime, adjustedCheckOutTime).toSeconds();
        long breakTimeInSeconds = Duration.parse(shift.getBreakTime()).getSeconds();
        long netWorkedSeconds = Math.max(totalSecondsWorked - breakTimeInSeconds, 0); // Ensure no negative working time

        // Set adjusted times and working hours
        attendance.setCheckInTime(adjustedCheckInTime);
        attendance.setCheckOutTime(adjustedCheckOutTime);
        attendance.setWorkingHours(netWorkedSeconds);
        attendance.setBreakTimeInSeconds(breakTimeInSeconds);

        // Calculate daily earnings
        double hoursWorked = netWorkedSeconds / 3600.0;
        double dailyEarnings = hoursWorked * employee.getWagesPerHour();

        // Convert to desired currency if necessary
        // Uncomment and use the currency conversion service if applicable
        // if (!"USD".equals(employee.getCurrency())) { // Assuming USD is the base currency
        //     dailyEarnings = currencyConversionService.convertCurrency(dailyEarnings, "USD", employee.getCurrency());
        // }

        attendance.setDailyEarnings(dailyEarnings);

        // Update attendance and shift statuses
        if (checkOutTime.isBefore(shift.getEndTime())) {
            attendance.setStatus(AttendanceStatus.EARLY_LEAVE);
            shift.setStatus(ShiftStatus.EARLY_LEAVE);
        } else {
            attendance.setStatus(AttendanceStatus.COMPLETED);
            shift.setStatus(ShiftStatus.COMPLETED);
        }

        shiftAllocationRepository.save(shift);
        return attendanceRepository.save(attendance);
    }


    // 3. Mark No Show
    public void markNoShowForEmployees(List<Long> shiftIds) {
        List<ShiftAllocation> shifts = shiftAllocationRepository.findAllById(shiftIds);
        LocalDateTime currentTime = LocalDateTime.now();

        for (ShiftAllocation shift : shifts) {
            if (shift.getStartTime().isBefore(currentTime)
                    && !attendanceRepository.existsByEmployeeIdAndDate(shift.getEmployee().getId(), shift.getStartTime().toLocalDate())) {
                shift.setStatus(ShiftStatus.NO_SHOW);  // Mark shift as No Show if no check-in was recorded
                shiftAllocationRepository.save(shift);
            }
        }
    }

    // 4. Get attendance records for an employee
    public List<Attendance> getAttendanceByEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    // 5. Get attendance records for an employee within a date range
    public List<Attendance> getAttendanceByEmployeeAndDateRange(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByEmployeeIdAndDateBetween(employeeId, startDate, endDate);
    }

    public Page<Attendance> getAllAttendanceWithPagination(int page, int size) {
        return attendanceRepository.findAll(PageRequest.of(page, size));
    }

    public Page<Attendance> getFilteredAttendance(int page, int size, Long userId, String startDate, String endDate) {
        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if (startDate != null && !startDate.isEmpty()) {
            startDateTime = LocalDate.parse(startDate, formatter).atStartOfDay();
        }
        if (endDate != null && !endDate.isEmpty()) {
            endDateTime = LocalDate.parse(endDate, formatter).atTime(23, 59, 59);
        }

        if (userId != null && startDateTime != null && endDateTime != null) {
            // Filter by userId and date range
            return attendanceRepository.findByEmployeeIdAndCheckInTimeBetweenOrCheckOutTimeBetween(
                    userId, startDateTime, endDateTime, startDateTime, endDateTime, PageRequest.of(page, size));
        } else if (userId != null) {
            // Filter by userId only
            return attendanceRepository.findByEmployeeId(userId, PageRequest.of(page, size));
        } else if (startDateTime != null && endDateTime != null) {
            // Filter by date range only
            return attendanceRepository.findByCheckInTimeBetweenOrCheckOutTimeBetween(
                    startDateTime, endDateTime, startDateTime, endDateTime, PageRequest.of(page, size));
        } else {
            // No filters, return all records
            return attendanceRepository.findAll(PageRequest.of(page, size));
        }
    }

}
