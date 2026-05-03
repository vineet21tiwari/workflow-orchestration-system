package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.dto.EmployeeDashboardResponse;
import com.etherium.roaster_management.dto.UpdateUser;
import com.etherium.roaster_management.entity.Admin;
import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.User;
import com.etherium.roaster_management.security.JwtTokenProvider;
import com.etherium.roaster_management.service.CurrencyConversionService;
import com.etherium.roaster_management.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private CurrencyConversionService currencyConversionService;

    /**
     * API to convert an amount from one currency to another
     *
     * @param amount       The amount to convert
     * @param fromCurrency The source currency (e.g., USD)
     * @param toCurrency   The target currency (e.g., EUR)
     * @return The converted amount and details
     */
    @PostMapping("/currency-convert")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_EMPLOYEE')")
    public ResponseEntity<Map<String, Object>> convertCurrency(
            @RequestParam double amount,
            @RequestParam String fromCurrency,
            @RequestParam String toCurrency) {

        double convertedAmount = currencyConversionService.convertCurrency(amount, fromCurrency, toCurrency);

        Map<String, Object> response = new HashMap<>();
        response.put("amount", amount);
        response.put("fromCurrency", fromCurrency);
        response.put("toCurrency", toCurrency);
        response.put("convertedAmount", convertedAmount);

        return ResponseEntity.ok(response);
    }

    // Update profile with photo and certificates
    @PutMapping("/update-profile")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<? extends User> updateUserProfile(
            @RequestParam Long userId,
            @RequestParam(required = false) MultipartFile profilePhoto, // New Profile Photo
            @RequestParam(required = false) List<MultipartFile> addCertificates, // Add New Certificates
            @RequestParam(required = false) List<String> deleteCertificates, // Delete Certificate URLs
            @RequestParam(required = false) Boolean removeProfilePhoto, // Remove Profile Photo Flag
            @ModelAttribute UpdateUser userDetails) throws IOException {

        // Update profile and handle file uploads
        User updatedUser = userService.updateUserProfile(userId, userDetails, profilePhoto, addCertificates,deleteCertificates,removeProfilePhoto);

        // Check the type of user and return the appropriate response
        if (updatedUser instanceof Employee) {
            return ResponseEntity.ok((Employee) updatedUser);
        } else if (updatedUser instanceof Admin) {
            return ResponseEntity.ok((Admin) updatedUser);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping()
    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
    public ResponseEntity<User> deleteUser(@RequestParam Long userId) {
        User updatedUser = userService.deleteUser(userId);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/create-employee")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Employee> createEmployeeOrContractor(@RequestBody Employee employeeDetails) {
        Employee createdEmployee = userService.createEmployeeWithDefaults(employeeDetails);
        return ResponseEntity.ok(createdEmployee);
    }

    @GetMapping("/contractor")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<Employee> getContractors(@RequestParam Long employeeId) {
        Employee createdEmployee = userService.getContractorDetails(employeeId);
        return ResponseEntity.ok(createdEmployee);
    }

    @PostMapping("/allocate-contractor")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> AllocateContractor(@RequestParam Long contractorId, @RequestBody List<Long> employeeIds) {
        userService.assignTeam(contractorId,employeeIds);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/remove-contractor")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> removeContractor(@RequestParam Long employeeId) {
        userService.removeContractorAssignment(employeeId);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/contractors")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<Page<Employee>> getAllContractors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ) {
        Page<Employee> contractors = userService.getAllContractors(page,size,sortBy);
        return ResponseEntity.ok(contractors);
    }

    @Transactional
    @PutMapping("{userId}/reset-password")
    public ResponseEntity<String> resetPassword(@PathVariable Long userId,
                                                @RequestParam String newPassword) {
        String response = userService.resetPassword(userId, newPassword);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/details/{userId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<User> getUserDetails(@PathVariable Long userId,@RequestHeader("Authorization") String token) {

        // Retrieve user details from the database
        User user = userService.getUserById(userId);

        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/employee-dashboard/{userId}")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    public ResponseEntity<EmployeeDashboardResponse> getEmployeeDashboardData(@PathVariable Long userId) {
        EmployeeDashboardResponse dashboardResponse = userService.getEmployeeDashboardData(userId);
        return ResponseEntity.ok(dashboardResponse);
    }



}
