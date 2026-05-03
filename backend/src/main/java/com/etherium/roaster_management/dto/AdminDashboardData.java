package com.etherium.roaster_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardData {

    private int tentativeShifts;
    private int openShifts;
    private int noShowShifts;
    private int leaveRequests;
}
