package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.CollectorDto;
import com.bit.backend.services.CollectorServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// REST API for collectors: /api/v1/collector
@RestController
@RequestMapping("/api/v1")
public class CollectorController {
    private final CollectorServiceI collectorService;

    public CollectorController(CollectorServiceI collectorService) {
        this.collectorService = collectorService;
    }

    /** GET
     * /api/v1/collector
     * all collectors (ADD THIS BLOCK)
     */
    @GetMapping("/collector")
    public ResponseEntity<ApiListResponse<CollectorDto>> getAll() {
        return ResponseEntity.ok(ApiListResponse.of(collectorService.getAllCollectors()));
    }

    /** GET
     * /api/v1/collector/{id}
     * one collector
     */
    @GetMapping("/collector/{id}")
    public ResponseEntity<ApiListResponse<CollectorDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(collectorService.getCollectorById(id)));
    }

    /** POST
     * /api/v1/collector
     * create (status Pending),
     * returns 201
     */
    @PostMapping("/collector")
    public ResponseEntity<ApiListResponse<CollectorDto>> add(@RequestBody CollectorDto dto) {
        CollectorDto created = collectorService.addCollector(dto);
        return ResponseEntity.created(URI.create("/api/v1/collector/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * /api/v1/collector/{id}
     * update
     */
    @PutMapping("/collector/{id}")
    public ResponseEntity<ApiListResponse<CollectorDto>> update(@PathVariable long id,
                                                                @RequestBody CollectorDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(collectorService.updateCollector(id, dto)));
    }

    /** PUT
     * /api/v1/collector/{id}/approve
     * Pending to Active
     */
    @PutMapping("/collector/{id}/approve")
    public ResponseEntity<ApiListResponse<CollectorDto>> approve(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(collectorService.approveCollector(id)));
    }

    /** PUT
     * /api/v1/collector/{id}/reject
     * Pending to Rejected
     */
    @PutMapping("/collector/{id}/reject")
    public ResponseEntity<ApiListResponse<CollectorDto>> reject(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(collectorService.rejectCollector(id)));
    }

    /** DELETE
     * /api/v1/collector/{id}
     * delete
     */
    @DeleteMapping("/collector/{id}")
    public ResponseEntity<ApiListResponse<CollectorDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(collectorService.deleteCollector(id)));
    }
}
