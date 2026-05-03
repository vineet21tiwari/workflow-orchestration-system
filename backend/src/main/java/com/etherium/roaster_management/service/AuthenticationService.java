package com.etherium.roaster_management.service;

import com.etherium.roaster_management.dto.LoginRequest;
import com.etherium.roaster_management.dto.LoginResponse;
import com.etherium.roaster_management.dto.SignupRequest;
import com.etherium.roaster_management.entity.User;
import com.etherium.roaster_management.enums.Role;
import com.etherium.roaster_management.repository.UserRepository;
import com.etherium.roaster_management.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    // Signup method
    public User signup(SignupRequest signupRequest) {
        User user = new User();
        user.setEmail(signupRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));  // Encode the password
        user.getRoles().add(signupRequest.getAdmin() ? Role.ROLE_ADMIN : Role.ROLE_EMPLOYEE);

        return userRepository.save(user);
    }

    // Login method
    public LoginResponse login(LoginRequest loginRequest) {
        // Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        // Get the authenticated user's details (Spring Security's UserDetails)
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Fetch the custom User entity from the database using the email
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate JWT token using UserDetails (contains username and authorities/roles)
        String token = jwtTokenProvider.generateToken(userDetails);

        // Return the JWT token in the response
        return new LoginResponse(token);
    }
}
