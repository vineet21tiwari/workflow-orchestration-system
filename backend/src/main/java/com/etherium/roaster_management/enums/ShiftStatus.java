package com.etherium.roaster_management.enums;

public enum ShiftStatus {

    TENTATIVE,  // When the shift is tentatively scheduled
    OPEN,       // When the shift is open and awaiting allocation
    WORKING,    // When the employee has clocked in and is working
    NO_SHOW,    // When the employee is marked as no-show
    LATE_ARRIVAL,  // When the employee arrives late
    EARLY_LEAVE,   // When the employee leaves early
    MISSING_CLOCK_OUT,  // When the employee did not clock out
    COMPLETED,  // When the shift is successfully completed
    CANCELLED ,  // If the shift is canceled
    UNPUBLISHED_SHIFT
}
