package com.etherium.roaster_management.entity;

import com.etherium.roaster_management.enums.AttendanceStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Employee employee;

    private LocalDate date;

    private LocalDateTime checkInTime;   // LocalDateTime for date and time of check-in
    private LocalDateTime checkOutTime;  // LocalDateTime for date and time of check-out

    @Enumerated(EnumType.STRING)
    private AttendanceStatus status;  // Status like WORKING, NO_SHOW, LATE_ARRIVAL, etc.

    private long workedHours;  // Storing the worked hours in seconds (optional, can be calculated dynamically)

    // Optionally, we can store a reason for late or absent (e.g., explanation if available)
    private String reason;  // Optional reason for absent, late, etc.

    private long breakTimeInSeconds; // Break time in seconds
    private long workingHours;       // Net working hours in seconds
    private Double dailyEarnings;    // Total cost for the day
}
