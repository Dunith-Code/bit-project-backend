package com.bit.backend.services;

import com.bit.backend.dtos.ServiceZoneDto;
import java.util.List;

/** Operations for Service Zone Management (Module 8) */
public interface ServiceZoneServiceI {
    ServiceZoneDto addZone(ServiceZoneDto dto);     // Create
    List<ServiceZoneDto> getAllZones();             // Read all
    List<ServiceZoneDto> getActivateZones();        // Read Active only
    ServiceZoneDto getZoneById(long id);            // Read one
    ServiceZoneDto updateZone(long id, ServiceZoneDto dto);     // Update
    ServiceZoneDto deleteZone(long id);             // Delete
}
