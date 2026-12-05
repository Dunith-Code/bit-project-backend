package com.bit.backend.services;

import com.bit.backend.dtos.UserManageDto;
import java.util.List;

// Operations for User Management (Module 1)
public interface UserManagementServiceI {
    List<UserManageDto> getAllUsers();              // Read all
    UserManageDto getUserById(long id);             // Read one
    UserManageDto createUser(UserManageDto dto);    // Create
    UserManageDto updateUser(long id, UserManageDto dto);       // Update
    UserManageDto deleteUser(long id);                      // Delete
}
