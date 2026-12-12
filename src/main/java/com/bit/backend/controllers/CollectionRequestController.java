package com.bit.backend.controllers;

import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.CollectionRequestDto;
import com.bit.backend.services.CollectionRequestServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** REST API for collection requests
 * /api/v1/collection-request
 */
@RestController
@RequestMapping("/api/v1")
public class CollectionRequestController {

    private final CollectionRequestServiceI requestService;

    public CollectionRequestController(CollectionRequestServiceI requestService) {
        this.requestService = requestService;
    }

    /** GET
     * /api/v1/collection-request?status=New
     * all requests, optional status filter
     */
    @GetMapping("/collection-request")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> getAll(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiListResponse.of(requestService.getAllRequests(status)));
    }

    /** GET
     * /api/v1/collection-request/my
     * requests of the logged-in customer
     */
    @GetMapping("/collection-request/my")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> getMine() {
        return ResponseEntity.ok(ApiListResponse.of(requestService.getMyRequests()));
    }

    /** GET
     * /api/v1/collection-request/{id}
     * one request
     */
    @GetMapping("/collection-request/{id}")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(requestService.getRequestById(id)));
    }

    /** POST
     * /api/v1/collection-request
     * create (status New), returns 201
     */
    @PostMapping("/collection-request")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> add(@RequestBody CollectionRequestDto dto) {
        CollectionRequestDto created = requestService.addRequest(dto);
        return ResponseEntity.created(URI.create("/api/v1/collection-request/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * /api/v1/collection-request/{id}
     * update (only New)
     */
    @PutMapping("/collection-request/{id}")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> update(@PathVariable long id,
                                                                        @RequestBody CollectionRequestDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(requestService.updateRequest(id, dto)));
    }

    /** PUT
     * /api/v1/collection-request/{id}/cancel
     * New or Scheduled -> Cancelled
     */
    @PutMapping("/collection-request/{id}/cancel")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> cancel(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(requestService.cancelRequest(id)));
    }

    /** DELETE
     * /api/v1/collection-request/{id}
     * delete (only New or Cancelled) */
    @DeleteMapping("/collection-request/{id}")
    public ResponseEntity<ApiListResponse<CollectionRequestDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(requestService.deleteRequest(id)));
    }
}
