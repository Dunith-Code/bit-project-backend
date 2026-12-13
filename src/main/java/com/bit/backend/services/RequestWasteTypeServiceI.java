package com.bit.backend.services;

import com.bit.backend.dtos.RequestWasteTypeDto;
import java.util.List;

// operations for the waste types listed on a collection request
public interface RequestWasteTypeServiceI {
    List<RequestWasteTypeDto> getWasteTypesOfRequest(long requestId);                                // Read
    RequestWasteTypeDto addWasteType(long requestId, Long wasteTypeId, Integer approxBags);         // Create
    RequestWasteTypeDto updateApproxBags(long requestId, long wasteTypeId, Integer approxBags);     // Update
    RequestWasteTypeDto removeWasteType(long requestId, long wasteTypeId);                          // Delete
}
