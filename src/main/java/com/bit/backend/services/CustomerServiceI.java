package com.bit.backend.services;

import com.bit.backend.dtos.CustomerDto;
import java.util.List;

// Operations for Customer Management (Module 6)
public interface CustomerServiceI {
    CustomerDto addCustomer(CustomerDto dto);       // Create
    List<CustomerDto> getAllCustomers();            // Read all
    CustomerDto getCustomerById(long id);           // Read one
    CustomerDto getMyProfile();                     // Read the logged in user
    CustomerDto updateCustomer(long id, CustomerDto dto);       // Update
    CustomerDto deleteCustomer(long id);                        // Delete
}
