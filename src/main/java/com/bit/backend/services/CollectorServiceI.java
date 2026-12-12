package com.bit.backend.services;

import com.bit.backend.dtos.CollectorDto;
import java.util.List;

public interface CollectorServiceI {
    CollectorDto addCollector(CollectorDto dto);               // Create (starts Pending)
    List<CollectorDto> getAllCollectors();                     // Read all
    CollectorDto getCollectorById(long id);                    // Read one
    CollectorDto updateCollector(long id, CollectorDto dto);   // Update
    CollectorDto deleteCollector(long id);                     // Delete
    CollectorDto approveCollector(long id);                    // Pending -> Active
    CollectorDto rejectCollector(long id);                     // Pending -> Rejected
}
