package com.etherium.roaster_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceReport {

    private String firstName;
    private String lastName;
    private long totalAttendanceRecords;
    private long daysPresent;
    private long daysAbsent;

}
