package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.CollectorZoneDto;
import com.bit.backend.services.CollectorZoneServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** REST API for the zones of a collector
 * /api/v1/collector/{id}/zone
 * */
@RestController
@RequestMapping("/api/v1")
public class CollectorZoneController {
    private final CollectorZoneServiceI linkService;

    public CollectorZoneController(CollectorZoneServiceI linkService) {
        this.linkService = linkService;
    }

    /** GET
     * zones this collector covers
     */
    @GetMapping("/collector/{collectorId}/zone")
    public ResponseEntity<ApiListResponse<CollectorZoneDto>> getAll(@PathVariable long collectorId) {
        return ResponseEntity.ok(ApiListResponse.of(linkService.getZonesOfCollector(collectorId)));
    }

    /** POST
     * add a zone, body { "zoneId": 3 }
     * returns 201
     */
    @PostMapping("/collector/{collectorId}/zone")
    public ResponseEntity<ApiListResponse<CollectorZoneDto>> add(@PathVariable long collectorId,
                                                                 @RequestBody CollectorZoneDto dto) {
        CollectorZoneDto created = linkService.addZone(collectorId, dto.getZoneId());
        return ResponseEntity
                .created(URI.create("/api/v1/collector/" + collectorId + "/zone/" + created.getZoneId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** DELETE
     * remove a zone from this collector
     */
    @DeleteMapping("/collector/{collectorId}/zone/{zoneId}")
    public ResponseEntity<ApiListResponse<CollectorZoneDto>> remove(@PathVariable long collectorId,
                                                                    @PathVariable long zoneId) {
        return ResponseEntity.ok(ApiListResponse.ofOne(linkService.removeZone(collectorId, zoneId)));
    }
}
