package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.WasteTypeDto;
import com.bit.backend.services.WasteTypeServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** RESR API for waste types */
@RestController
@RequestMapping("/api/v1")
public class WasteTypeController {

    private final WasteTypeServiceI wasteTypeService;

    public WasteTypeController(WasteTypeServiceI wasteTypeService) {
        this.wasteTypeService = wasteTypeService;
    }

    /** GET for list all*/
    @GetMapping("/waste-type")
    public ResponseEntity<ApiListResponse<WasteTypeDto>> getAll() {
        return ResponseEntity.ok(ApiListResponse.of(wasteTypeService.getAllWasteTypes()));
    }

    /** GET */
    @GetMapping("/waste-type/{id}")
    public ResponseEntity<ApiListResponse<WasteTypeDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(wasteTypeService.getWasteTypeById(id)));
    }

    /** POST */
    @PostMapping("/waste-type")
    public ResponseEntity<ApiListResponse<WasteTypeDto>> add(@RequestBody WasteTypeDto dto) {
        WasteTypeDto created = wasteTypeService.addWasteType(dto);
        return ResponseEntity.created(URI.create("/api/v1/waste-type/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT */
    @PutMapping("/waste-type/{id}")
    public ResponseEntity<ApiListResponse<WasteTypeDto>> update(@PathVariable long id, @RequestBody WasteTypeDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(wasteTypeService.updateWasteType(id, dto)));
    }

    /** DELETE */
    @DeleteMapping("/waste-type/{id}")
    public ResponseEntity<ApiListResponse<WasteTypeDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(wasteTypeService.deleteWasteType(id)));
    }
}
