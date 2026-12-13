package com.bit.backend.controllers;

import com.bit.backend.dtos.AdminDto;
import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.services.AdminServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** REST API for administrators
 * /api/v1/admin
 */
@RestController
@RequestMapping("/api/v1")
public class AdminController {

    private final AdminServiceI adminService;

    public AdminController(AdminServiceI adminService) {
        this.adminService = adminService;
    }

    /** GET
     * /api/v1/admin
     * list all
     */
    @GetMapping("/admin")
    public ResponseEntity<ApiListResponse<AdminDto>> getAll() {
        return ResponseEntity.ok(ApiListResponse.of(adminService.getAllAdmins()));
    }

    /** GET
     * /api/v1/admin/me
     * profile of the logged-in administrator
     */
    @GetMapping("/admin/me")
    public ResponseEntity<ApiListResponse<AdminDto>> getMine() {
        return ResponseEntity.ok(ApiListResponse.ofOne(adminService.getMyProfile()));
    }

    /** GET
     * /api/v1/admin/{id}
     * one administrator
     */
    @GetMapping("/admin/{id}")
    public ResponseEntity<ApiListResponse<AdminDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(adminService.getAdminById(id)));
    }

    /** POST
     * /api/v1/admin
     * create, returns 201
     */
    @PostMapping("/admin")
    public ResponseEntity<ApiListResponse<AdminDto>> add(@RequestBody AdminDto dto) {
        AdminDto created = adminService.addAdmin(dto);
        return ResponseEntity.created(URI.create("/api/v1/admin/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * /api/v1/admin/{id}
     * update
     */
    @PutMapping("/admin/{id}")
    public ResponseEntity<ApiListResponse<AdminDto>> update(@PathVariable long id,
                                                            @RequestBody AdminDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(adminService.updateAdmin(id, dto)));
    }

    /** DELETE
     * /api/v1/admin/{id}
     * delete
     */
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiListResponse<AdminDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(adminService.deleteAdmin(id)));
    }
}
