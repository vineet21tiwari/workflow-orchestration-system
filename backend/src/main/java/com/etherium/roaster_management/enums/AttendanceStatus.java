package com.etherium.roaster_management.enums;

public enum AttendanceStatus {
    WORKING,           // If present// If absent
    LATE_ARRIVAL,      // If employee arrives more than 15 minutes late from the scheduled time
    EARLY_LEAVE,       // If employee leaves earlier than the scheduled shift end time
    MISSING_CLOCK_OUT, // If the employee forgot to clock out
    CLOCKED_OUTSIDE_JOB_SITE, // If the employee clocked out from a location outside the job site
    COMPLETED

}
