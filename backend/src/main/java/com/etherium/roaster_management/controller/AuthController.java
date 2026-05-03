package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.dto.SignupRequest;
import com.etherium.roaster_management.entity.User;
import com.etherium.roaster_management.repository.UserRepository;
import com.etherium.roaster_management.security.JwtTokenProvider;
import com.etherium.roaster_management.service.CustomUserDetailsService;
import com.etherium.roaster_management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Query the user from the database using the email
        Optional<User> user = userRepository.findByEmail(email); // Assuming you have a method to find user by email

        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        String token = jwtTokenProvider.generateToken(userDetails);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("userId", String.valueOf(user.get().getId()));
        response.put("role", String.valueOf(user.get().getRoles().stream().findFirst()));

        return response;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        userService.createAdmin(signupRequest);
        return ResponseEntity.ok("User registered successfully!");
    }
}
