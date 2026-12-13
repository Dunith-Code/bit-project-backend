package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.RequestWasteTypeDto;
import com.bit.backend.services.RequestWasteTypeServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** REST API for the waste types of a request
 * /api/v1/collection-request/{id}/waste-type
 */
@RestController
@RequestMapping("/api/v1")
public class RequestWasteTypeController {

    private final RequestWasteTypeServiceI linkService;

    public RequestWasteTypeController(RequestWasteTypeServiceI linkService) {
        this.linkService = linkService;
    }

    /** GET
     * waste types of this request
     */
    @GetMapping("/collection-request/{requestId}/waste-type")
    public ResponseEntity<ApiListResponse<RequestWasteTypeDto>> getAll(@PathVariable long requestId) {
        return ResponseEntity.ok(ApiListResponse.of(linkService.getWasteTypesOfRequest(requestId)));
    }

    /** POST
     * add a waste type, body { "wasteTypeId": 3, "approxBags": 2 }, returns 201
     */
    @PostMapping("/collection-request/{requestId}/waste-type")
    public ResponseEntity<ApiListResponse<RequestWasteTypeDto>> add(@PathVariable long requestId,
                                                                    @RequestBody RequestWasteTypeDto dto) {
        RequestWasteTypeDto created =
                linkService.addWasteType(requestId, dto.getWasteTypeId(), dto.getApproxBags());
        return ResponseEntity
                .created(URI.create("/api/v1/collection-request/" + requestId + "/waste-type"))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * change the bag count, body { "approxBags": 4 }
     */
    @PutMapping("/collection-request/{requestId}/waste-type/{wasteTypeId}")
    public ResponseEntity<ApiListResponse<RequestWasteTypeDto>> update(@PathVariable long requestId,
                                                                       @PathVariable long wasteTypeId,
                                                                       @RequestBody RequestWasteTypeDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(
                linkService.updateApproxBags(requestId, wasteTypeId, dto.getApproxBags())));
    }

    /** DELETE
     * remove a waste type from this request
     */
    @DeleteMapping("/collection-request/{requestId}/waste-type/{wasteTypeId}")
    public ResponseEntity<ApiListResponse<RequestWasteTypeDto>> remove(@PathVariable long requestId,
                                                                       @PathVariable long wasteTypeId) {
        return ResponseEntity.ok(ApiListResponse.ofOne(linkService.removeWasteType(requestId, wasteTypeId)));
    }
}
