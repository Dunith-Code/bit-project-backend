package com.bit.backend.services.impl;

import com.bit.backend.config.SecurityUtils;
import com.bit.backend.dtos.CollectionJobDto;
import com.bit.backend.entities.*;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.CollectionJobMapper;
import com.bit.backend.repositories.*;
import com.bit.backend.services.CollectionJobServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

// Business rules for collection jobs
@Service
public class CollectionJobServiceImpl implements CollectionJobServiceI {

    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");
    private static final LocalTime DEFAULT_START = LocalTime.of(8, 0);   // when a request has no time window
    private static final List<String> PRIORITIES = List.of("Low", "Normal", "High", "Urgent");
    private static final Sort BY_SCHEDULE = Sort.by("scheduledAt").and(Sort.by("id"));

    private final CollectionJobRepository jobRepository;
    private final CollectionRequestRepository requestRepository;
    private final RequestWasteTypeRepository requestWasteTypeRepository;
    private final CollectorRepository collectorRepository;
    private final StatusRepository statusRepository;
    private final PrivilegeGroupUserRepository groupUserRepository;
    private final PrivilegeGroupRepository groupRepository;
    private final CollectorEligibilityService eligibilityService;
    private final CollectionJobMapper jobMapper;

    public CollectionJobServiceImpl(CollectionJobRepository jobRepository,
                                    CollectionRequestRepository requestRepository,
                                    RequestWasteTypeRepository requestWasteTypeRepository,
                                    CollectorRepository collectorRepository,
                                    StatusRepository statusRepository,
                                    PrivilegeGroupUserRepository groupUserRepository,
                                    PrivilegeGroupRepository groupRepository,
                                    CollectorEligibilityService eligibilityService,
                                    CollectionJobMapper jobMapper) {
        this.jobRepository = jobRepository;
        this.requestRepository = requestRepository;
        this.requestWasteTypeRepository = requestWasteTypeRepository;
        this.collectorRepository = collectorRepository;
        this.statusRepository = statusRepository;
        this.groupUserRepository = groupUserRepository;
        this.groupRepository = groupRepository;
        this.eligibilityService = eligibilityService;
        this.jobMapper = jobMapper;
    }

    // Create a job from a New request that has waste types and an Active zone
    @Override
    @Transactional
    public CollectionJobDto createFromRequest(long requestId) {
        CollectionRequestEntity request = requestRepository.findById(requestId)
                .orElseThrow(() -> new AppException("Request not found", HttpStatus.NOT_FOUND));
        if (!"New".equalsIgnoreCase(request.getStatus().getName())) {
            throw new AppException("Only a New request can become a job", HttpStatus.BAD_REQUEST);
        }
        if (jobRepository.existsByRequest_Id(requestId)) {
            throw new AppException("This request already has a job", HttpStatus.BAD_REQUEST);
        }
        List<RequestWasteTypeEntity> links = requestWasteTypeRepository.findByRequest_Id(requestId, Sort.by("id"));
        if (links.isEmpty()) {
            throw new AppException("Add at least one waste type to the request first", HttpStatus.BAD_REQUEST);
        }
        if (!"Active".equalsIgnoreCase(request.getZone().getStatus().getName())) {
            throw new AppException("The zone of this request is not Active", HttpStatus.BAD_REQUEST);
        }

        WasteTypeEntity primary = primaryWasteType(links);
        LocalTime start = request.getPreferredTimeFrom() != null ? request.getPreferredTimeFrom() : DEFAULT_START;
        LocalDateTime scheduledAt = LocalDateTime.of(request.getPreferredDate(), start);
        String priority = computePriority(request.getPriority(), primary.getHazardLevel());

        CollectionJobEntity job = new CollectionJobEntity();
        job.setSourceType("Request");
        job.setRequest(request);
        job.setZone(request.getZone());
        job.setWasteType(primary);
        job.setLatitude(request.getLatitude());
        job.setLongitude(request.getLongitude());
        job.setAddressText(request.getPickupAddress());
        job.setPriority(priority);
        job.setScheduledAt(scheduledAt);
        job.setDueAt(dueAt(scheduledAt, priority));
        job.setStatus(statusByName("Open"));

        CollectionJobEntity saved = jobRepository.save(job);
        saved.setJobCode(String.format("JOB-%03d", saved.getId()));

        request.setStatus(statusByName("Job Created"));        // the request is now being handled
        requestRepository.save(request);
        return jobMapper.toDto(jobRepository.save(saved));
    }

    // All jobs by schedule, optionally filtered by status and/or collector
    @Override
    public List<CollectionJobDto> getAllJobs(String statusName, Long collectorId) {
        boolean hasStatus = statusName != null && !statusName.isBlank();
        List<CollectionJobEntity> list;
        if (hasStatus && collectorId != null) {
            list = jobRepository.findByStatus_NameAndCollector_Id(statusName.trim(), collectorId, BY_SCHEDULE);
        } else if (hasStatus) {
            list = jobRepository.findByStatus_Name(statusName.trim(), BY_SCHEDULE);
        } else if (collectorId != null) {
            list = jobRepository.findByCollector_Id(collectorId, BY_SCHEDULE);
        } else {
            list = jobRepository.findAll(BY_SCHEDULE);
        }
        return jobMapper.toDtoList(list);
    }

    // Jobs assigned to the logged-in collector
    @Override
    public List<CollectionJobDto> getMyJobs() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException("Not logged in", HttpStatus.UNAUTHORIZED);
        }
        CollectorEntity collector = collectorRepository.findByUser_Id(userId)
                .orElseThrow(() -> new AppException("No collector profile for this user", HttpStatus.NOT_FOUND));
        return jobMapper.toDtoList(jobRepository.findByCollector_Id(collector.getId(), BY_SCHEDULE));
    }

    @Override
    public CollectionJobDto getJobById(long id) {
        return jobMapper.toDto(find(id));
    }

    /** Update priority and/or scheduled time of an Open job,
     * the deadline is recalculated
     */
    @Override
    @Transactional
    public CollectionJobDto updateJob(long id, CollectionJobDto dto) {
        CollectionJobEntity job = find(id);
        if (!"Open".equalsIgnoreCase(job.getStatus().getName())) {
            throw new AppException("Only Open jobs can be edited", HttpStatus.BAD_REQUEST);
        }
        if (dto.getPriority() != null && !dto.getPriority().isBlank()) {
            job.setPriority(normalizePriority(dto.getPriority()));
        }
        if (dto.getScheduledAt() != null) {
            if (dto.getScheduledAt().isBefore(LocalDateTime.now(SRI_LANKA))) {
                throw new AppException("Scheduled time cannot be in the past", HttpStatus.BAD_REQUEST);
            }
            job.setScheduledAt(dto.getScheduledAt());
        }
        job.setDueAt(dueAt(job.getScheduledAt(), job.getPriority()));
        return jobMapper.toDto(jobRepository.save(job));
    }

    // Admin assigns an eligible collector to an Open, Offered or Overdue job
    @Override
    @Transactional
    public CollectionJobDto assignJob(long id, Long collectorId) {
        if (collectorId == null) {
            throw new AppException("Collector is required", HttpStatus.BAD_REQUEST);
        }
        CollectionJobEntity job = find(id);
        String status = job.getStatus().getName();
        if (!"Open".equalsIgnoreCase(status) && !"Offered".equalsIgnoreCase(status)
                && !"Overdue".equalsIgnoreCase(status)) {
            throw new AppException("Only Open, Offered or Overdue jobs can be assigned", HttpStatus.BAD_REQUEST);
        }
        CollectorEntity collector = collectorRepository.findById(collectorId)
                .orElseThrow(() -> new AppException("Collector not found", HttpStatus.NOT_FOUND));

        String reason = eligibilityService.whyNotEligible(job, collector);
        if (reason != null) {
            throw new AppException(reason, HttpStatus.BAD_REQUEST);
        }
        job.setCollector(collector);
        job.setStatus(statusByName("Accepted"));
        return jobMapper.toDto(jobRepository.save(job));
    }

    // The collector starts work: Accepted -> In Progress
    @Override
    @Transactional
    public CollectionJobDto startJob(long id) {
        CollectionJobEntity job = find(id);
        checkActor(job);
        if (!"Accepted".equalsIgnoreCase(job.getStatus().getName())) {
            throw new AppException("Only an Accepted job can be started", HttpStatus.BAD_REQUEST);
        }
        job.setStartedAt(LocalDateTime.now(SRI_LANKA));
        job.setStatus(statusByName("In Progress"));
        return jobMapper.toDto(jobRepository.save(job));
    }

    /** Finish the job
     * In Progress -> Completed
     * (Module 15 will also require an after photo)
     */
    @Override
    @Transactional
    public CollectionJobDto completeJob(long id) {
        CollectionJobEntity job = find(id);
        checkActor(job);
        if (!"In Progress".equalsIgnoreCase(job.getStatus().getName())) {
            throw new AppException("Only an In Progress job can be completed", HttpStatus.BAD_REQUEST);
        }
        job.setCompletedAt(LocalDateTime.now(SRI_LANKA));
        job.setStatus(statusByName("Completed"));
        return jobMapper.toDto(jobRepository.save(job));
    }

    /** Cancel before work starts,
     * the linked request is cancelled too
     */
    @Override
    @Transactional
    public CollectionJobDto cancelJob(long id) {
        CollectionJobEntity job = find(id);
        String status = job.getStatus().getName();
        boolean cancellable = "Open".equalsIgnoreCase(status) || "Offered".equalsIgnoreCase(status)
                || "Accepted".equalsIgnoreCase(status) || "Overdue".equalsIgnoreCase(status);
        if (!cancellable) {
            throw new AppException("This job cannot be cancelled", HttpStatus.BAD_REQUEST);
        }
        job.setStatus(statusByName("Cancelled"));
        if (job.getRequest() != null) {
            job.getRequest().setStatus(statusByName("Cancelled"));
            requestRepository.save(job.getRequest());
        }
        return jobMapper.toDto(jobRepository.save(job));
    }

    /** Delete
     * only Cancelled jobs,
     * refused if other records use the job
     */
    @Override
    @Transactional
    public CollectionJobDto deleteJob(long id) {
        CollectionJobEntity job = find(id);
        if (!"Cancelled".equalsIgnoreCase(job.getStatus().getName())) {
            throw new AppException("Only Cancelled jobs can be deleted", HttpStatus.BAD_REQUEST);
        }
        CollectionJobDto dto = jobMapper.toDto(job);           // copy to return
        try {
            jobRepository.delete(job);
            jobRepository.flush();                             // check the database now
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This job is used by other records and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    // helpers

    private CollectionJobEntity find(long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new AppException("Job not found", HttpStatus.NOT_FOUND));
    }

    // Only the assigned collector or an administrator may start or complete a job
    private void checkActor(CollectionJobEntity job) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException("Not logged in", HttpStatus.UNAUTHORIZED);
        }
        boolean assignedCollector = job.getCollector() != null
                && job.getCollector().getUser().getId().equals(userId);
        if (!assignedCollector && !isAdmin(userId)) {
            throw new AppException("Only the assigned collector or an administrator can do this",
                    HttpStatus.FORBIDDEN);
        }
    }

    private boolean isAdmin(Long userId) {
        return groupUserRepository.findFirstByUserId(userId.intValue())
                .flatMap(link -> groupRepository.findById((long) link.getAuthGroupId()))
                .map(group -> "Administrators".equalsIgnoreCase(group.getGroupName()))
                .orElse(false);
    }

    // The most hazardous waste type of the request (ties: lowest id)
    private WasteTypeEntity primaryWasteType(List<RequestWasteTypeEntity> links) {
        return links.stream()
                .map(RequestWasteTypeEntity::getWasteType)
                .min(Comparator.comparingInt((WasteTypeEntity w) -> -hazardRank(w.getHazardLevel()))
                        .thenComparing(WasteTypeEntity::getId))
                .orElseThrow();
    }

    private int hazardRank(String hazard) {
        if (hazard == null) {
            return 0;
        }
        return switch (hazard.trim().toLowerCase()) {
            case "high" -> 2;
            case "medium" -> 1;
            default -> 0;
        };
    }

    /** Request priority, raised by hazard
     * High hazard -> Urgent, Medium -> at least High
     */
    private String computePriority(String requestPriority, String hazardLevel) {
        int requested = priorityRank(requestPriority);
        int minimum = switch (hazardRank(hazardLevel)) {
            case 2 -> 3;        // Urgent
            case 1 -> 2;        // High
            default -> 0;
        };
        return PRIORITIES.get(Math.max(requested, minimum));
    }

    private int priorityRank(String priority) {
        for (int i = 0; i < PRIORITIES.size(); i++) {
            if (PRIORITIES.get(i).equalsIgnoreCase(priority)) {
                return i;
            }
        }
        return 1;               // unknown means Normal
    }

    private String normalizePriority(String priority) {
        return PRIORITIES.stream()
                .filter(p -> p.equalsIgnoreCase(priority.trim()))
                .findFirst()
                .orElseThrow(() -> new AppException(
                        "Priority must be Low, Normal, High or Urgent", HttpStatus.BAD_REQUEST));
    }

    /** Deadline
     * scheduled time plus Urgent 4 h, High 24 h, Normal 72 h, Low 7 days
     */
    private LocalDateTime dueAt(LocalDateTime scheduledAt, String priority) {
        long hours = switch (priority) {
            case "Urgent" -> 4;
            case "High" -> 24;
            case "Normal" -> 72;
            default -> 168;
        };
        return scheduledAt.plusHours(hours);
    }

    private StatusEntity statusByName(String name) {
        return statusRepository.findByName(name)
                .orElseThrow(() -> new AppException("Status '" + name + "' is missing. Run the job SQL.",
                        HttpStatus.INTERNAL_SERVER_ERROR));
    }

}
