package com.etherium.roaster_management.entity;

import com.etherium.roaster_management.enums.EmploymentType;
import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Employee extends User {

    private String firstName;
    private String middleName;
    private String lastName;
    private String mobile;

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    private Boolean roasterAccess;
    private Boolean mobileAttendanceAccess;
    private String state;

    private Integer remainingLeaves=20;
    // Remaining leaves

    private LocalDateTime dateOfBirth;

    private LocalDateTime joiningDate;

    private String address;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<EmployeeLeave> leaves;

    @ManyToOne
    @JoinColumn(name = "contractor_id")
    @JsonBackReference // Prevent cyclic loop for contractor reference
    private Employee contractor;

    @OneToMany(mappedBy = "contractor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference // Allow serialization of teams
    private List<Employee> teams = new ArrayList<>();


    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore // Prevent serialization
    private List<ShiftAllocation> shiftAllocations = new ArrayList<>();

    private Double wagesPerHour; // Hourly wage of the employee
    private String currency;    // Currency (e.g., USD, INR)

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Double getWagesPerHour() {
        return wagesPerHour;
    }

    public void setWagesPerHour(Double wagesPerHour) {
        this.wagesPerHour = wagesPerHour;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }



    public void setRemainingLeaves(Integer remainingLeaves) {
        this.remainingLeaves = remainingLeaves;
    }

    public List<Employee> getTeams() {
        return teams;
    }


    public void setTeams(List<Employee> teams) {
        this.teams = teams;
    }



    public Employee getContractor() {
        return contractor;
    }

    public void setContractor(Employee contractor) {
        this.contractor = contractor;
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

    public List<EmployeeLeave> getLeaves() {
        return leaves;
    }

    public void setLeaves(List<EmployeeLeave> leaves) {
        this.leaves = leaves;
    }

    public List<ShiftAllocation> getShiftAllocations() {
        return shiftAllocations;
    }

    public void setShiftAllocations(List<ShiftAllocation> shiftAllocations) {
        this.shiftAllocations = shiftAllocations;
    }
}
