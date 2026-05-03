package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Attendance;
import com.etherium.roaster_management.entity.ShiftAllocation;
import com.etherium.roaster_management.enums.AttendanceStatus;
import com.etherium.roaster_management.enums.ShiftStatus;
import com.etherium.roaster_management.repository.AttendanceRepository;
import com.etherium.roaster_management.repository.ShiftAllocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceSchedulerService {

    @Autowired
    private ShiftAllocationRepository shiftAllocationRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Scheduled(fixedRate = 1800000) // Runs every hour
    public void updateShiftAndAttendanceStatuses() {
        LocalDateTime currentTime = LocalDateTime.now();
        System.out.println("Scheduler triggered at: " + LocalDateTime.now());
        // Fetch all shifts where end time has passed and status is not already updated
        List<ShiftAllocation> shifts = shiftAllocationRepository.findAllByEndTimeBeforeAndStatusNot(
                currentTime, ShiftStatus.COMPLETED);

        for (ShiftAllocation shift : shifts) {
            if (shift.getAttendanceId() == null) {
                // Mark the shift as NO_SHOW
                shift.setStatus(ShiftStatus.NO_SHOW);
            } else {
                Attendance attendance = attendanceRepository.findById(shift.getAttendanceId()).orElse(null);
                if (attendance != null && attendance.getCheckOutTime() == null) {
                    // Mark the shift and attendance as MISSING_CLOCK_OUT
                    shift.setStatus(ShiftStatus.MISSING_CLOCK_OUT);
                    attendance.setStatus(AttendanceStatus.MISSING_CLOCK_OUT);
                    attendanceRepository.save(attendance);
                }
            }
            shiftAllocationRepository.save(shift);
        }
    }
}
