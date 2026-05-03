package com.etherium.roaster_management.dto;

public class EmployeeDashboardResponse {

    private long pendingLeavesCount;
    private long totalShiftsCount;
    private long upcomingShiftsCount;
    private long completedShiftsCount;

    // Constructor
    public EmployeeDashboardResponse(long pendingLeavesCount, long totalShiftsCount, long upcomingShiftsCount, long completedShiftsCount) {
        this.pendingLeavesCount = pendingLeavesCount;
        this.totalShiftsCount = totalShiftsCount;
        this.upcomingShiftsCount = upcomingShiftsCount;
        this.completedShiftsCount = completedShiftsCount;
    }

    // Getters and Setters
    public long getPendingLeavesCount() {
        return pendingLeavesCount;
    }

    public void setPendingLeavesCount(long pendingLeavesCount) {
        this.pendingLeavesCount = pendingLeavesCount;
    }

    public long getTotalShiftsCount() {
        return totalShiftsCount;
    }

    public void setTotalShiftsCount(long totalShiftsCount) {
        this.totalShiftsCount = totalShiftsCount;
    }

    public long getUpcomingShiftsCount() {
        return upcomingShiftsCount;
    }

    public void setUpcomingShiftsCount(long upcomingShiftsCount) {
        this.upcomingShiftsCount = upcomingShiftsCount;
    }

    public long getCompletedShiftsCount() {
        return completedShiftsCount;
    }

    public void setCompletedShiftsCount(long completedShiftsCount) {
        this.completedShiftsCount = completedShiftsCount;
    }
}
