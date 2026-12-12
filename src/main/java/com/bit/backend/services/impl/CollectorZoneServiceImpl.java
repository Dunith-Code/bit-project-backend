package com.bit.backend.services.impl;

import com.bit.backend.dtos.CollectorZoneDto;
import com.bit.backend.entities.CollectorEntity;
import com.bit.backend.entities.CollectorZoneEntity;
import com.bit.backend.entities.ServiceZoneEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.CollectorZoneMapper;
import com.bit.backend.repositories.CollectorRepository;
import com.bit.backend.repositories.CollectorZoneRepository;
import com.bit.backend.repositories.ServiceZoneRepository;
import com.bit.backend.services.CollectorZoneServiceI;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Rules for assigning zones to collectors
@Service
public class CollectorZoneServiceImpl implements CollectorZoneServiceI {

    private final CollectorZoneRepository linkRepository;
    private final CollectorRepository collectorRepository;
    private final ServiceZoneRepository zoneRepository;
    private final CollectorZoneMapper linkMapper;

    public CollectorZoneServiceImpl(CollectorZoneRepository linkRepository,
                                    CollectorRepository collectorRepository,
                                    ServiceZoneRepository zoneRepository,
                                    CollectorZoneMapper linkMapper) {
        this.linkRepository = linkRepository;
        this.collectorRepository = collectorRepository;
        this.zoneRepository = zoneRepository;
        this.linkMapper = linkMapper;
    }

    /** Zones of one collector
     * sorted by name
     */
    @Override
    public List<CollectorZoneDto> getZonesOfCollector(long collectorId) {
        findCollector(collectorId);                            // 404 if it does not exist
        return linkMapper.toDtoList(
                linkRepository.findByCollector_Id(collectorId, Sort.by("zone.zoneName")));
    }

    /** Add
     * zone must exist and be Active, and not already linked
     */
    @Override
    @Transactional
    public CollectorZoneDto addZone(long collectorId, Long zoneId) {
        if (zoneId == null) {
            throw new AppException("Zone is required", HttpStatus.BAD_REQUEST);
        }
        CollectorEntity collector = findCollector(collectorId);
        ServiceZoneEntity zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new AppException("Zone not found", HttpStatus.NOT_FOUND));

        if (zone.getStatus() == null
                || !"Active".equalsIgnoreCase(zone.getStatus().getName())) {
            throw new AppException("Only Active zones can be assigned", HttpStatus.BAD_REQUEST);
        }
        if (linkRepository.existsByCollector_IdAndZone_Id(collectorId, zoneId)) {
            throw new AppException("This collector already covers this zone", HttpStatus.BAD_REQUEST);
        }
        CollectorZoneEntity link = new CollectorZoneEntity();
        link.setCollector(collector);
        link.setZone(zone);
        return linkMapper.toDto(linkRepository.save(link));
    }

    // Remove the link between a collector and a zone
    @Override
    @Transactional
    public CollectorZoneDto removeZone(long collectorId, long zoneId) {
        CollectorZoneEntity link = linkRepository
                .findByCollector_IdAndZone_Id(collectorId, zoneId)
                .orElseThrow(() -> new AppException(
                        "This collector does not cover that zone", HttpStatus.NOT_FOUND));
        CollectorZoneDto dto = linkMapper.toDto(link);         // copy to return
        linkRepository.delete(link);
        return dto;
    }

    private CollectorEntity findCollector(long collectorId) {
        return collectorRepository.findById(collectorId)
                .orElseThrow(() -> new AppException("Collector not found", HttpStatus.NOT_FOUND));
    }
}
