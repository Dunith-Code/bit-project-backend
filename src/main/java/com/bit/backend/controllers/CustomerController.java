package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.CustomerDto;
import com.bit.backend.services.CustomerServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** REST API for customers
 * /api/v1/customer
 */
@RestController
@RequestMapping("/api/v1")
public class CustomerController {

    private final CustomerServiceI customerService;

    public CustomerController(CustomerServiceI customerService) {
        this.customerService = customerService;
    }

    /** GET
     * /api/v1/customer
     * list all */
    @GetMapping("/customer")
    public ResponseEntity<ApiListResponse<CustomerDto>> getAll() {
        return ResponseEntity.ok(ApiListResponse.of(customerService.getAllCustomers()));
    }

    /** GET
     * /api/v1/customer/me
     * profile of the logged-in user
     */
    @GetMapping("/customer/me")
    public ResponseEntity<ApiListResponse<CustomerDto>> getMine() {
        return ResponseEntity.ok(ApiListResponse.ofOne(customerService.getMyProfile()));
    }

    /** GET
     * /api/v1/customer/{id}
     * one customer
     */
    @GetMapping("/customer/{id}")
    public ResponseEntity<ApiListResponse<CustomerDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(customerService.getCustomerById(id)));
    }

    /** POST
     * /api/v1/customer
     * create, returns 201
     */
    @PostMapping("/customer")
    public ResponseEntity<ApiListResponse<CustomerDto>> add(@RequestBody CustomerDto dto) {
        CustomerDto created = customerService.addCustomer(dto);
        return ResponseEntity.created(URI.create("/api/v1/customer/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * /api/v1/customer/{id}
     * update
     */
    @PutMapping("/customer/{id}")
    public ResponseEntity<ApiListResponse<CustomerDto>> update(@PathVariable long id,
                                                               @RequestBody CustomerDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(customerService.updateCustomer(id, dto)));
    }

    /** DELETE
     * /api/v1/customer/{id}
     * delete
     */
    @DeleteMapping("/customer/{id}")
    public ResponseEntity<ApiListResponse<CustomerDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(customerService.deleteCustomer(id)));
    }
}
