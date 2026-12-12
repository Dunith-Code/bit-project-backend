package com.bit.backend.services;

import com.bit.backend.dtos.CollectorWasteTypeDto;
import java.util.List;

// Operations for the waste types a collector handles
public interface CollectorWasteTypeServiceI {
    List<CollectorWasteTypeDto> getWasteTypesOfCollector(long collectorId);                 // Read
    CollectorWasteTypeDto addWasteType(long collectorId, Long wasteTypeId);                 // Create
    CollectorWasteTypeDto removeWasteType(long collectorId, long wasteTypeId);
}
