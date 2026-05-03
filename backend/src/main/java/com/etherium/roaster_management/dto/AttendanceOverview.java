package com.etherium.roaster_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
@Getter
@Setter
@NoArgsConstructor
public class AttendanceOverview {

    private long workingCount;
    private long noShowCount;
    private long lateArrivalCount;
    private long earlyLeaveCount;
    private long missingClockOutCount; // Day-wise attendance breakdown

    // Constructor to match query results
    public AttendanceOverview(Long workingCount, Long noShowCount, Long lateArrivalCount, Long earlyLeaveCount, Long missingClockOutCount) {
        this.workingCount = (workingCount != null) ? workingCount : 0L;
        this.noShowCount = (noShowCount != null) ? noShowCount : 0L;
        this.lateArrivalCount = (lateArrivalCount != null) ? lateArrivalCount : 0L;
        this.earlyLeaveCount = (earlyLeaveCount != null) ? earlyLeaveCount : 0L;
        this.missingClockOutCount = (missingClockOutCount != null) ? missingClockOutCount : 0L;
    }
}
