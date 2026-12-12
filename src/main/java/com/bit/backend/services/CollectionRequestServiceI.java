package com.bit.backend.services;

import com.bit.backend.dtos.CollectionRequestDto;
import java.util.List;

// Operations for Collection Request Management (Module 11)
public interface CollectionRequestServiceI {
    CollectionRequestDto addRequest(CollectionRequestDto dto);              // Create (status New)
    List<CollectionRequestDto> getAllRequests(String statusName);           // Read all, optional status filter
    List<CollectionRequestDto> getMyRequests();                             // Read the logged-in customer's requests
    CollectionRequestDto getRequestById(long id);                           // Read one
    CollectionRequestDto updateRequest(long id, CollectionRequestDto dto);  // Update (only New)
    CollectionRequestDto cancelRequest(long id);                            // New or Scheduled -> Cancelled
    CollectionRequestDto deleteRequest(long id);                            // Delete (only New or Cancelled)
}
