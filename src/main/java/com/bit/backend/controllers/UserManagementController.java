package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.UserManageDto;
import com.bit.backend.services.UserManagementServiceI;
import com.bit.backend.services.impl.UserManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// REST API for user management
@RestController
@RequestMapping("/api/v1")
public class UserManagementController {

    private final UserManagementServiceI userService;

    public UserManagementController(UserManagementServiceI userService) {
        this.userService = userService;
    }

    /** GET /api/v1/user
    * list all users
    */
    @GetMapping("/user")
    public ResponseEntity<ApiListResponse<UserManageDto>> getAll() {
        return ResponseEntity.ok(ApiListResponse.of(userService.getAllUsers()));
    }

    /** GET
     * /api/v1/user/{id}
     * one user
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<ApiListResponse<UserManageDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(userService.getUserById(id)));
    }

    /** POST
     * /api/v1/user
     * create, returns 201
     */
    @PostMapping("/user")
    public ResponseEntity<ApiListResponse<UserManageDto>> create(@RequestBody UserManageDto dto) {
        UserManageDto created = userService.createUser(dto);
        return ResponseEntity.created(URI.create("/api/v1/user/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * /api/v1/user/{id}
     * update
     */
    @PutMapping("/user/{id}")
    public ResponseEntity<ApiListResponse<UserManageDto>> update(@PathVariable long id,
                                                                 @RequestBody UserManageDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(userService.updateUser(id, dto)));
    }

    /** DELETE
     * /api/v1/user/{id}
     * delete
     */
    @DeleteMapping("/user/{id}")
    public ResponseEntity<ApiListResponse<UserManageDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(userService.deleteUser(id)));
    }
}
