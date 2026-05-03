package com.etherium.roaster_management.service;

import com.etherium.roaster_management.dto.EmployeeDashboardResponse;
import com.etherium.roaster_management.dto.SignupRequest;
import com.etherium.roaster_management.dto.UpdateUser;
import com.etherium.roaster_management.entity.Admin;
import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.User;
import com.etherium.roaster_management.enums.LeaveStatus;
import com.etherium.roaster_management.enums.Role;
import com.etherium.roaster_management.enums.ShiftStatus;
import com.etherium.roaster_management.repository.AdminRepository;
import com.etherium.roaster_management.repository.EmployeeRepository;
import com.etherium.roaster_management.repository.LeaveRepository;
import com.etherium.roaster_management.repository.UserRepository;
import com.etherium.roaster_management.exception.ResourceNotFoundException;
import com.etherium.roaster_management.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CurrencyConversionService currencyConversionService;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    // Create an employee with default values and send reset password link
    public Employee createEmployeeWithDefaults(Employee employeeDetails) {
        Employee employee = new Employee();
        employee.setEmail(employeeDetails.getEmail());

        Employee employee1 = employeeRepository.findByEmail(employee.getEmail());
        if(employee1!=null){
            throw  new ResourceNotFoundException("This email id already exist");
        }

        employee.setPassword(passwordEncoder.encode("defaultPassword"));  // Set default or random password
        Set<Role> roles = new HashSet<>();
        for(Role x : employeeDetails.getRoles()){
            if(x.equals(Role.ROLE_CONTRACTOR))
                roles.add(Role.ROLE_CONTRACTOR);
            if(x.equals(Role.ROLE_EMPLOYEE))
                roles.add(Role.ROLE_EMPLOYEE);
        }

        employee.setRoles(roles);  // Assuming roles are enums
        employee.setActive(true);  // Enable the employee account

        // Set common employee fields
        setCommonEmployeeFields(employee, employeeDetails);
        employee.setEmploymentType(employeeDetails.getEmploymentType());  // Default employment type
        employee.setRemainingLeaves(20);  // Default remaining leaves
        employee.setJoiningDate(LocalDateTime.now());

        // Save employee
        Employee savedEmployee = employeeRepository.save(employee);

        // Load the UserDetails for the newly created employee
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(employee.getEmail());

        // Generate password reset token (JWT) using the UserDetails
        String resetToken = jwtTokenProvider.generateToken(userDetails);

        // Generate the password reset link
        String resetLink = "http://localhost:8080/api/users/reset-password?token=" + resetToken;

        // Optionally send the email (commented out here)
        // emailService.sendPasswordResetEmail(employee.getEmail(), resetLink);

        return savedEmployee;
    }

    private void setCommonEmployeeFields(Employee employee, Employee employeeDetails) {
        employee.setFirstName(employeeDetails.getFirstName());
        employee.setMiddleName(employeeDetails.getMiddleName());
        employee.setLastName(employeeDetails.getLastName());
        employee.setMobile(employeeDetails.getMobile());
        employee.setRoasterAccess(employeeDetails.getRoasterAccess());
        employee.setMobileAttendanceAccess(employeeDetails.getMobileAttendanceAccess());
        employee.setState(employeeDetails.getState());
    }

    public Page<Employee> getAllContractors(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return employeeRepository.findByRolesContaining(Role.ROLE_CONTRACTOR,pageable);
    }

    public Employee getContractorDetails(Long employeeId) {
        // Find the contractor
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor not found"));

        return employee.getContractor();
    }

    public void assignTeam(Long contractorId, List<Long> employeeIds) {
        // Find the contractor
        Employee contractor = employeeRepository.findById(contractorId)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor not found"));

        // Fetch all employees and assign the contractor
        List<Employee> employees = employeeRepository.findAllById(employeeIds);
        for (Employee employee : employees) {
            employee.setContractor(contractor); // Assign contractor
        }

        contractor.getTeams().addAll(employees); // Add employees to contractor's team

        // Save all entities
        employeeRepository.saveAll(employees);
        employeeRepository.save(contractor);
    }

    public void removeContractorAssignment(Long employeeId) {
        // Fetch the employee
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        // Remove contractor assignment
        Employee contractor = employee.getContractor();
        if (contractor != null) {
            contractor.getTeams().remove(employee); // Remove employee from contractor's team
            employee.setContractor(null); // Unassign contractor
            employeeRepository.save(contractor);
        }

        // Save the updated employee
        employeeRepository.save(employee);
    }



    // 1. Create Admin
    public Admin createAdmin(SignupRequest signupRequest) {
        Admin admin = new Admin();
        admin.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        admin.setEmail(signupRequest.getEmail());
        admin.setRoles(new HashSet<>());
        admin.getRoles().add(Role.ROLE_ADMIN);
        return adminRepository.save(admin);
    }
    public User                                                                                                            updateUserProfile(
            Long userId,
            UpdateUser userDetails,
            MultipartFile profilePhoto,
            List<MultipartFile> addCertificates, // Renamed to reflect purpose
            List<String> deleteCertificates,     // Deletion list
            Boolean removeProfilePhoto           // Flag for removing profile photo
    ) throws IOException {

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Handle Employee-specific and Admin-specific updates
        if (existingUser instanceof Employee) {
            updateEmployeeFields((Employee) existingUser, userDetails);
        } else if (existingUser instanceof Admin) {
            updateAdminFields((Admin) existingUser, userDetails);
        }

        // Handle Profile Photo Removal
        if (Boolean.TRUE.equals(removeProfilePhoto)) {
            if (existingUser.getProfilePhoto() != null) {
                s3Service.deleteFromS3(existingUser.getProfilePhoto()); // Delete from S3
                existingUser.setProfilePhoto(null); // Remove from DB
            }
        }

        // Handle Profile Photo Upload
        if (profilePhoto != null && !profilePhoto.isEmpty()) {
            String profilePhotoUrl = s3Service.uploadToS3(profilePhoto, "profile-photos");
            existingUser.setProfilePhoto(profilePhotoUrl);
        }

        // Handle Certificates Deletion
        if (deleteCertificates != null && !deleteCertificates.isEmpty()) {

            List<String> existingCertificates = new ArrayList<>(existingUser.getCertificates());
            for (String certUrl : deleteCertificates) {
                s3Service.deleteFromS3(certUrl); // Delete from S3

                URL url = new URL(certUrl);
                String bucketKey = url.getPath().substring(1);

                // Remove from the list
                existingCertificates.remove(bucketKey);
            }
            existingUser.setCertificates(existingCertificates); // Update DB
        }

        // Handle Certificates Upload
        if (addCertificates != null && !addCertificates.isEmpty()) {
            List<String> existingCertificates = new ArrayList<>(existingUser.getCertificates());
            for (MultipartFile certificate : addCertificates) {
                String certificateUrl = s3Service.uploadToS3(certificate, "certificates");
                existingCertificates.add(certificateUrl); // Add new certificate URL
            }
            existingUser.setCertificates(existingCertificates);
        }

        // Save updated user to the database
        return userRepository.save(existingUser);
    }

    public EmployeeDashboardResponse getEmployeeDashboardData(Long userId) {
        Employee employee = employeeRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        // Fetch pending leave requests
        long pendingLeavesCount = employee.getLeaves().stream()
                .filter(leave -> leave.getLeaveStatus() == LeaveStatus.PENDING)
                .count();

        // Fetch total shifts for the user
        long totalShiftsCount = employee.getShiftAllocations().size();

        // Fetch upcoming shifts for the user
        long upcomingShiftsCount = employee.getShiftAllocations().stream()
                .filter(shift -> shift.getStartTime().isAfter(LocalDateTime.now()))
                .count();

        // Fetch completed shifts for the user
        long completedShiftsCount = employee.getShiftAllocations().stream()
                .filter(shift -> shift.getStatus() == ShiftStatus.COMPLETED)
                .count();

        return new EmployeeDashboardResponse(
                pendingLeavesCount,
                totalShiftsCount,
                upcomingShiftsCount,
                completedShiftsCount
        );
    }





    private void updateEmployeeFields(Employee employee, UpdateUser userDetails) {
        String dateOfBirth = userDetails.getDateOfBirth();
        String joiningDate = userDetails.getJoiningDate();

        if (dateOfBirth != null && !dateOfBirth.isEmpty()) {
            try {
                employee.setDateOfBirth(LocalDateTime.parse(dateOfBirth, DateTimeFormatter.ISO_DATE_TIME)); // ISO-8601 format
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date-time format: " + dateOfBirth, e);
            }
        }

        if (joiningDate != null && !joiningDate.isEmpty()) {
            try {
                employee.setJoiningDate(LocalDateTime.parse(joiningDate, DateTimeFormatter.ISO_DATE_TIME)); // ISO-8601 format
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date-time format: " + joiningDate, e);
            }
        }

        if (userDetails.getWagesPerHour() != null) {
            employee.setWagesPerHour(userDetails.getWagesPerHour());
        }

        if (userDetails.getCurrency() != null) {
            employee.setCurrency(userDetails.getCurrency());
        }

        employee.setFirstName(userDetails.getFirstName());
        employee.setMiddleName(userDetails.getMiddleName());
        employee.setLastName(userDetails.getLastName());
        employee.setMobile(userDetails.getMobile());
        employee.setState(userDetails.getState());
        employee.setEmploymentType(userDetails.getEmploymentType());
        employee.setRoasterAccess(userDetails.getRoasterAccess());
        employee.setMobileAttendanceAccess(userDetails.getMobileAttendanceAccess());
        employee.setRemainingLeaves(Integer.valueOf(userDetails.getRemainingLeaves()));
    }

    private void updateAdminFields(Admin admin, UpdateUser userDetails) {
        String dateOfBirth = userDetails.getDateOfBirth();
        String joiningDate = userDetails.getJoiningDate();

        if (dateOfBirth != null && !dateOfBirth.isEmpty()) {
            try {
                admin.setDateOfBirth(LocalDateTime.parse(dateOfBirth, DateTimeFormatter.ISO_DATE_TIME)); // ISO-8601 format
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date-time format: " + dateOfBirth, e);
            }
        }

        if (joiningDate != null && !joiningDate.isEmpty()) {
            try {
                admin.setJoiningDate(LocalDateTime.parse(joiningDate, DateTimeFormatter.ISO_DATE_TIME)); // ISO-8601 format
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date-time format: " + joiningDate, e);
            }
        }

        admin.setFirstName(userDetails.getFirstName());
        admin.setMiddleName(userDetails.getMiddleName());
        admin.setLastName(userDetails.getLastName());
        admin.setMobile(userDetails.getMobile());
        admin.setState(userDetails.getState());
        admin.setRoasterAccess(userDetails.getRoasterAccess());
        admin.setMobileAttendanceAccess(userDetails.getMobileAttendanceAccess());
        admin.setRemainingLeaves(Integer.valueOf(userDetails.getRemainingLeaves()));
    }


//    public Employee updateUserProfile(Long userId, UpdateUser userDetails, MultipartFile profilePhoto, List<MultipartFile> certificates) throws IOException {
//        Employee existingUser = employeeRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//         String dateOfBirth = userDetails.getDateOfBirth();
//         String joiningDate = userDetails.getJoiningDate();
//        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
//            return null; // Handle null or empty strings
//        }
//        try {
//            existingUser.setDateOfBirth(LocalDateTime.parse(dateOfBirth, DateTimeFormatter.ISO_DATE_TIME)); // ISO-8601 format
//        } catch (DateTimeParseException e) {
//            throw new IllegalArgumentException("Invalid date-time format: " + dateOfBirth, e);
//        }
//
//        if (joiningDate== null || joiningDate.isEmpty()) {
//            return null; // Handle null or empty strings
//        }
//        try {
//            existingUser.setJoiningDate(LocalDateTime.parse(dateOfBirth, DateTimeFormatter.ISO_DATE_TIME)); // ISO-8601 format
//        } catch (DateTimeParseException e) {
//            throw new IllegalArgumentException("Invalid date-time format: " + dateOfBirth, e);
//        }
//
//        // Update basic fields
//        existingUser.setFirstName(userDetails.getFirstName());
//        existingUser.setMiddleName(userDetails.getMiddleName());
//        existingUser.setLastName(userDetails.getLastName());
//        existingUser.setMobile(userDetails.getMobile());
//        existingUser.setState(userDetails.getState());
//
//
//        // Update profile photo (convert MultipartFile to byte[] and store directly in DB)
//        if (profilePhoto != null && !profilePhoto.isEmpty()) {
//            byte[] profilePhotoBytes = profilePhoto.getBytes();  // Convert MultipartFile to byte[]
//            existingUser.setProfilePhoto(profilePhotoBytes);     // Store photo as byte[]
//        }
//
//        // Update certificates (convert each MultipartFile to byte[] and store directly in DB)
//        if (certificates != null && !certificates.isEmpty()) {
//            List<byte[]> certificateBytesList = new ArrayList<>();
//            for (MultipartFile certificateFile : certificates) {
//                byte[] certificateBytes = certificateFile.getBytes();  // Convert MultipartFile to byte[]
//                certificateBytesList.add(certificateBytes);
//            }
//            existingUser.setCertificates(certificateBytesList);  // Store certificates as byte[]
//        }
//
//        // Save the updated user
//        return employeeRepository.save(existingUser);
//    }



    // Method to send confirmation email with the generated password (mocked for simplicity)
    private void sendConfirmationEmail(String email, String password) {
        // Implement actual email sending logic here (e.g., using Spring Mail or a third-party service)
        System.out.println("Sending confirmation email to " + email + " with password: " + password);
    }

    public User deleteUser(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
        return user;
    }

    public void updatePassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public User getUserById(Long id) {
        User user = userRepository.findById(id).orElse(null); // Fetch user by ID

        if (user != null) {
            // Generate a presigned URL for the profile photo
            if (user.getProfilePhoto() != null) {
                String presignedProfilePhotoUrl = s3Service.generatePresignedUrl(user.getProfilePhoto());
                user.setProfilePhoto(presignedProfilePhotoUrl); // Update profile photo URL
            }

            // Generate presigned URLs for certificates
            if (user.getCertificates() != null && !user.getCertificates().isEmpty()) {
                List<String> presignedCertificateUrls = user.getCertificates().stream()
                        .map(s3Service::generatePresignedUrl)
                        .collect(Collectors.toList());
                user.setCertificates(presignedCertificateUrls); // Update certificate URLs
            }
        }

        return user;
    }

    // Method to extract user ID from token
    public Long extractUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey("your_secret_key") // Use your secret key here
                .parseClaimsJws(token)
                .getBody();
        return Long.parseLong(claims.getSubject()); // Convert user ID to Long
    }

    @Transactional
    public String resetPassword(Long userId, String newPassword) {
        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found with ID: " + userId);
        }

        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword)); // You may hash the password before saving.
        userRepository.save(user);
        return "Password successfully reset for userId: " + userId;
    }
}
