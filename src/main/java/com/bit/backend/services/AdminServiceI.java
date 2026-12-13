package com.bit.backend.services;

import com.bit.backend.dtos.AdminDto;

import java.util.List;

// Operations for Admin Management (Module 5)
public interface AdminServiceI {
    AdminDto addAdmin(AdminDto dto);            // Create
    List<AdminDto> getAllAdmins();              // Read all
    AdminDto getAdminById(long id);                // Read one
    AdminDto getMyProfile();                       // Read the logged-in administrator's profile
    AdminDto updateAdmin(long id, AdminDto dto);   // Update
    AdminDto deleteAdmin(long id);                 // Delete
}
