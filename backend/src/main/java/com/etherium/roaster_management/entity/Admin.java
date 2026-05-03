package com.etherium.roaster_management.entity;

import com.etherium.roaster_management.enums.EmploymentType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Admin extends User {

    private String firstName;
    private String middleName;
    private String lastName;
    private String mobile;

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    private Boolean roasterAccess;
    private Boolean mobileAttendanceAccess;
    private String state;

    private Integer remainingLeaves=30; // Remaining leaves

    private LocalDateTime dateOfBirth;

    private LocalDateTime joiningDate;

    private String address;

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

    public int getRemainingLeaves() {
        return remainingLeaves;
    }

    public void setRemainingLeaves(int remainingLeaves) {
        this.remainingLeaves = remainingLeaves;
    }

    public LocalDateTime getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDateTime dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public LocalDateTime getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDateTime joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
