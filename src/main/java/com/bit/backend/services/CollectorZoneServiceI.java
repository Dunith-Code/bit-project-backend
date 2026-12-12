package com.bit.backend.services;

import com.bit.backend.dtos.CollectorZoneDto;
import java.util.List;

// Operations for the zones a collector covers
public interface CollectorZoneServiceI {
    List<CollectorZoneDto> getZonesOfCollector(long collectorId);     // Read
    CollectorZoneDto addZone(long collectorId, Long zoneId);          // Create
    CollectorZoneDto removeZone(long collectorId, long zoneId);       // Delete
}
