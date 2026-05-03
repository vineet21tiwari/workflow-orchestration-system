package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.entity.Admin;
import com.etherium.roaster_management.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Admin Management", description = "APIs for managing admins")
@RestController
@RequestMapping("/v1/admins")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Operation(summary = "Create a new admin")
    @PostMapping
    public ResponseEntity<Admin> createAdmin(@RequestBody Admin admin) {
        return ResponseEntity.ok(adminService.createAdmin(admin));
    }

    @Operation(summary = "Update an existing admin")
    @PutMapping("/{adminId}")
    public ResponseEntity<Admin> updateAdmin(@PathVariable Long adminId, @RequestBody Admin adminDetails) {
        return ResponseEntity.ok(adminService.updateAdmin(adminId, adminDetails));
    }

    @Operation(summary = "Get all admins")
    @GetMapping
    public ResponseEntity<List<Admin>> getAllAdmins() {
        return ResponseEntity.ok(adminService.getAllAdmins());
    }

    @Operation(summary = "Delete an admin by ID")
    @DeleteMapping("/{adminId}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long adminId) {
        adminService.deleteAdmin(adminId);
        return ResponseEntity.noContent().build();
    }
}

