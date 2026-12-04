package com.bit.backend.services;

import com.bit.backend.dtos.WasteTypeDto;
import java.util.List;

/** Operations for Waste Type Management */
public interface WasteTypeServiceI {
    WasteTypeDto addWasteType(WasteTypeDto dto);                    // Create
    List<WasteTypeDto> getAllWasteTypes();                          // Read all
    WasteTypeDto getWasteTypeById(long id);                         // Read one
    WasteTypeDto updateWasteType(long id, WasteTypeDto dto);        // Update
    WasteTypeDto deleteWasteType(long id);                          // Delete
}
