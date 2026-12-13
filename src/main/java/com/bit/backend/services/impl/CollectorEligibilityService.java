package com.bit.backend.services.impl;

import com.bit.backend.entities.CollectionJobEntity;
import com.bit.backend.entities.CollectorEntity;
import com.bit.backend.entities.RequestWasteTypeEntity;
import com.bit.backend.entities.WasteTypeEntity;
import com.bit.backend.repositories.CollectorWasteTypeRepository;
import com.bit.backend.repositories.CollectorZoneRepository;
import com.bit.backend.repositories.RequestWasteTypeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Can this collector take this job? (matching filters of the proposal)
 * Returns null when yes, or the reason when no
 */
@Service
public class CollectorEligibilityService {

    private final CollectorZoneRepository collectorZoneRepository;
    private final CollectorWasteTypeRepository collectorWasteTypeRepository;
    private final RequestWasteTypeRepository requestWasteTypeRepository;

    public CollectorEligibilityService(CollectorZoneRepository collectorZoneRepository,
                                       CollectorWasteTypeRepository collectorWasteTypeRepository,
                                       RequestWasteTypeRepository requestWasteTypeRepository) {
        this.collectorZoneRepository = collectorZoneRepository;
        this.collectorWasteTypeRepository = collectorWasteTypeRepository;
        this.requestWasteTypeRepository = requestWasteTypeRepository;
    }

    public String whyNotEligible(CollectionJobEntity job, CollectorEntity collector) {
        // 1. Collector must be Active
        if (!"Active".equalsIgnoreCase(collector.getStatus().getName())) {
            return "The collector is not Active";
        }

        // 2. Collector must cover the job's zone
        if (!collectorZoneRepository.existsByCollector_IdAndZone_Id(collector.getId(), job.getZone().getId())) {
            return "The collector does not cover the zone " + job.getZone().getZoneName();
        }

        // 3. Collector must handle every waste type of the job
        boolean needsLicense = false;
        for (WasteTypeEntity waste : requiredWasteTypes(job)) {
            if (!collectorWasteTypeRepository.existsByCollector_IdAndWasteType_Id(collector.getId(), waste.getId())) {
                return "The collector does not handle " + waste.getTypeName();
            }
            if (waste.isRequiresSpecialLicense()) {
                needsLicense = true;
            }
        }

        // 4. Licence for hazardous or medical waste
        if (needsLicense && !collector.isSpecialLicense()) {
            return "The job needs a collector with a special licence";
        }

        // 5. Vehicle capacity must cover the load
        BigDecimal load = job.getRequest() != null ? job.getRequest().getEstimatedWeightKg() : null;
        BigDecimal capacity = collector.getMaxCapacityKg();
        if (load != null && capacity != null && capacity.compareTo(load) < 0) {
            return "The vehicle capacity (" + capacity + " kg) is smaller than the load (" + load + " kg)";
        }
        return null;
    }

    // All waste types of a request, or the single waste type of a report job
    private List<WasteTypeEntity> requiredWasteTypes(CollectionJobEntity job) {
        if (job.getRequest() != null) {
            return requestWasteTypeRepository.findByRequest_Id(job.getRequest().getId(), Sort.by("id"))
                    .stream().map(RequestWasteTypeEntity::getWasteType).toList();
        }
        return List.of(job.getWasteType());
    }

}
