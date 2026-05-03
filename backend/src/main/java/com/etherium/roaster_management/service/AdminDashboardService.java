package com.etherium.roaster_management.service;

import com.etherium.roaster_management.dto.AdminDashboardData;
import com.etherium.roaster_management.dto.AttendanceOverview;
import com.etherium.roaster_management.enums.LeaveStatus;
import com.etherium.roaster_management.enums.ShiftStatus;
import com.etherium.roaster_management.repository.ShiftAllocationRepository;
import com.etherium.roaster_management.repository.LeaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminDashboardService {

    @Autowired
    private ShiftAllocationRepository shiftAllocationRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    // 1. Get admin dashboard data (tentative shifts, leave requests, availability requests)
    public AdminDashboardData getDashboardData() {
        AdminDashboardData dashboardData = new AdminDashboardData();
        dashboardData.setTentativeShifts(shiftAllocationRepository.countByStatus(ShiftStatus.TENTATIVE));
        dashboardData.setOpenShifts(shiftAllocationRepository.countByStatus(ShiftStatus.OPEN));
        dashboardData.setNoShowShifts(shiftAllocationRepository.countByStatus(ShiftStatus.NO_SHOW));
        dashboardData.setLeaveRequests(leaveRepository.countByLeaveStatus(LeaveStatus.PENDING));
        return dashboardData;
    }

    // 2. Get weekly attendance overview (by date range)
    public AttendanceOverview getWeeklyAttendanceOverview(LocalDateTime startDate, LocalDateTime endDate, Long userId) {
        if (userId != null) {
            return shiftAllocationRepository.getAttendanceOverviewByUser(startDate, endDate, userId);
        } else {
            return shiftAllocationRepository.getAttendanceOverview(startDate, endDate);
        }
    }

}
