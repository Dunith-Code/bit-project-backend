package com.bit.backend.controllers;


import com.bit.backend.dtos.ApiListResponse;
import com.bit.backend.dtos.CollectionJobDto;
import com.bit.backend.services.CollectionJobServiceI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/** REST API for collection jobs
 * /api/v1/collection-job
 */
@RestController
@RequestMapping("/api/v1")
public class CollectionJobController {

    private final CollectionJobServiceI jobService;

    public CollectionJobController(CollectionJobServiceI jobService) {
        this.jobService = jobService;
    }

    /** GET
     * /api/v1/collection-job?status=Open&collectorId=3
     * all jobs, optional filters
     */
    @GetMapping("/collection-job")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long collectorId) {
        return ResponseEntity.ok(ApiListResponse.of(jobService.getAllJobs(status, collectorId)));
    }

    /** GET
     * /api/v1/collection-job/my
     * jobs of the logged-in collector
     */
    @GetMapping("/collection-job/my")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> getMine() {
        return ResponseEntity.ok(ApiListResponse.of(jobService.getMyJobs()));
    }

    /** GET
     * /api/v1/collection-job/{id}
     * one job
     */
    @GetMapping("/collection-job/{id}")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> getById(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.getJobById(id)));
    }

    /** POST
     * /api/v1/collection-job/from-request/{requestId}
     * create a job from a request, returns 201
     */
    @PostMapping("/collection-job/from-request/{requestId}")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> createFromRequest(@PathVariable long requestId) {
        CollectionJobDto created = jobService.createFromRequest(requestId);
        return ResponseEntity.created(URI.create("/api/v1/collection-job/" + created.getId()))
                .body(ApiListResponse.ofOne(created));
    }

    /** PUT
     * /api/v1/collection-job/{id}
     * change priority / scheduled time (only Open)
     */
    @PutMapping("/collection-job/{id}")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> update(@PathVariable long id,
                                                                    @RequestBody CollectionJobDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.updateJob(id, dto)));
    }

    /** PUT
     * /api/v1/collection-job/{id}/assign
     * body { "collectorId": 3 }
     */
    @PutMapping("/collection-job/{id}/assign")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> assign(@PathVariable long id,
                                                                    @RequestBody CollectionJobDto dto) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.assignJob(id, dto.getCollectorId())));
    }

    /** PUT
     * /api/v1/collection-job/{id}/start
     * Accepted -> In Progress
     */
    @PutMapping("/collection-job/{id}/start")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> start(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.startJob(id)));
    }

    /** PUT
     * /api/v1/collection-job/{id}/complete
     * In Progress -> Completed
     */
    @PutMapping("/collection-job/{id}/complete")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> complete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.completeJob(id)));
    }

    /** PUT
     * /api/v1/collection-job/{id}/cancel
     * cancel the job and its request
     */
    @PutMapping("/collection-job/{id}/cancel")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> cancel(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.cancelJob(id)));
    }

    /** DELETE
     * /api/v1/collection-job/{id}
     * delete (only Cancelled)
     */
    @DeleteMapping("/collection-job/{id}")
    public ResponseEntity<ApiListResponse<CollectionJobDto>> delete(@PathVariable long id) {
        return ResponseEntity.ok(ApiListResponse.ofOne(jobService.deleteJob(id)));
    }
}
