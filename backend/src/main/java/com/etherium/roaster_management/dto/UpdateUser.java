package com.etherium.roaster_management.dto;

import com.etherium.roaster_management.enums.EmploymentType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class UpdateUser {
    private String firstName;
    private String middleName;
    private String lastName;
    private String mobile;

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    private Boolean roasterAccess;
    private Boolean mobileAttendanceAccess;
    private String state;
    private Boolean active;

    private String remainingLeaves; // Remaining leaves

    private String dateOfBirth;

    private String joiningDate;

    private Double wagesPerHour; // Hourly wage
    private String currency;    // Currency code (e.g., USD, INR)

    public Double getWagesPerHour() {
        return wagesPerHour;
    }

    public void setWagesPerHour(Double wagesPerHour) {
        this.wagesPerHour = wagesPerHour;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public Boolean getRoasterAccess() {
        return roasterAccess;
    }

    public void setRoasterAccess(Boolean roasterAccess) {
        this.roasterAccess = roasterAccess;
    }

    public Boolean getMobileAttendanceAccess() {
        return mobileAttendanceAccess;
    }

    public void setMobileAttendanceAccess(Boolean mobileAttendanceAccess) {
        this.mobileAttendanceAccess = mobileAttendanceAccess;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getRemainingLeaves() {
        return remainingLeaves;
    }

    public void setRemainingLeaves(String remainingLeaves) {
        this.remainingLeaves = remainingLeaves;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(String joiningDate) {
        this.joiningDate = joiningDate;
    }
}
