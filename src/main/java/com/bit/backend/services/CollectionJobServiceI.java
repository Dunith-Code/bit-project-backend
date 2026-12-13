package com.bit.backend.services;


import com.bit.backend.dtos.CollectionJobDto;

import java.util.List;

// Operations for Collection Job Management (Module 13)
public interface CollectionJobServiceI {
    CollectionJobDto createFromRequest(long requestId);             // Create
    List<CollectionJobDto> getAllJobs(String statusName, Long collectorId);         // Read all, optional filters
    List<CollectionJobDto> getMyJobs();                             //  Read the logged-in collector's jobs
    CollectionJobDto getJobById(long id);                           // Read one
    CollectionJobDto updateJob(long id, CollectionJobDto dto);      // Update priority / time (only open)
    CollectionJobDto assignJob(long id, Long collectorId);          // Admin assigns a collector
    CollectionJobDto startJob(long id);           // Accepted -> In progress
    CollectionJobDto completeJob(long id);                         // In Progress -> Completed
    CollectionJobDto cancelJob(long id);                           // -> Cancelled
    CollectionJobDto deleteJob(long id);                           // Delete (only Cancelled)
}
