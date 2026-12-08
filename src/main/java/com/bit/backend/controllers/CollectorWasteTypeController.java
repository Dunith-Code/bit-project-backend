package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.CollectorWasteTypeDto;
import com.bit.backend.services.CollectorWasteTypeServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * REST API for the waste types of a collector
 * /api/v1/collector/{id}/waste-type
 */
@RestController
@RequestMapping("/api/v1")
public class CollectorWasteTypeController {
    private final CollectorWasteTypeServiceI linkService;

    public CollectorWasteTypeController(CollectorWasteTypeServiceI linkService) {
        this.linkService = linkService;
    }

    /** GET
     * waste types this collector handles
     */
    @GetMapping("/collector/{collectorId}/waste-type")
    public ResponseEntity<ApiListResponse<CollectorWasteTypeDto>> getAll(@PathVariable long collectorId) {
        return ResponseEntity.ok(ApiListResponse.of(linkService.getWasteTypesOfCollector(collectorId)));
    }

    /** POST
     * add a waste type, body { "wasteTypeId": 3 },
     * returns 201
     */
    @PostMapping("/collector/{collectorId}/waste-type")
    public ResponseEntity<ApiListResponse<CollectorWasteTypeDto>> add(@PathVariable long collectorId,
                                                                      @RequestBody CollectorWasteTypeDto dto) {
        CollectorWasteTypeDto created = linkService.addWasteType(collectorId, dto.getWasteTypeId());
        return ResponseEntity
                .created(URI.create("/api/v1/collector/" + collectorId + "/waste-type"))
                .body(ApiListResponse.ofOne(created));
    }

    /** DELETE
     * remove a waste type from this collector
     */
    @DeleteMapping("/collector/{collectorId}/waste-type/{wasteTypeId}")
    public ResponseEntity<ApiListResponse<CollectorWasteTypeDto>> remove(@PathVariable long collectorId,
                                                                         @PathVariable long wasteTypeId) {
        return ResponseEntity.ok(ApiListResponse.ofOne(linkService.removeWasteType(collectorId, wasteTypeId)));
    }
}
