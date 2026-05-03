package com.etherium.roaster_management.dto;

import com.etherium.roaster_management.enums.LeaveType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequest{

    private LeaveType leaveType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String description;  // Optional

}
