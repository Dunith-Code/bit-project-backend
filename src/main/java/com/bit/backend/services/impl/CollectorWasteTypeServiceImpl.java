package com.bit.backend.services.impl;

import com.bit.backend.dtos.CollectorWasteTypeDto;
import com.bit.backend.entities.CollectorEntity;
import com.bit.backend.entities.CollectorWasteTypeEntity;
import com.bit.backend.entities.WasteTypeEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.CollectorWasteTypeMapper;
import com.bit.backend.repositories.CollectorRepository;
import com.bit.backend.repositories.CollectorWasteTypeRepository;
import com.bit.backend.repositories.WasteTypeRepository;
import com.bit.backend.services.CollectorWasteTypeServiceI;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Rules for assigning waste types to collectors
@Service
public class CollectorWasteTypeServiceImpl implements CollectorWasteTypeServiceI {
    private final CollectorWasteTypeRepository linkRepository;
    private final CollectorRepository collectorRepository;
    private final WasteTypeRepository wasteTypeRepository;
    private final CollectorWasteTypeMapper linkMapper;

    public CollectorWasteTypeServiceImpl(CollectorWasteTypeRepository linkRepository,
                                         CollectorRepository collectorRepository,
                                         WasteTypeRepository wasteTypeRepository,
                                         CollectorWasteTypeMapper linkMapper) {
        this.linkRepository = linkRepository;
        this.collectorRepository = collectorRepository;
        this.wasteTypeRepository = wasteTypeRepository;
        this.linkMapper = linkMapper;
    }

    // Waste types of one collector, sorted by name
    @Override
    public List<CollectorWasteTypeDto> getWasteTypesOfCollector(long collectorId) {
        findCollector(collectorId);                            // 404 if it does not exist
        return linkMapper.toDtoList(
                linkRepository.findByCollector_Id(collectorId, Sort.by("wasteType.typeName")));
    }

    /** Add
     * no duplicates, and licensed waste only for licensed collectors
     */
    @Override
    @Transactional
    public CollectorWasteTypeDto addWasteType(long collectorId, Long wasteTypeId) {
        if (wasteTypeId == null) {
            throw new AppException("Waste type is required", HttpStatus.BAD_REQUEST);
        }
        CollectorEntity collector = findCollector(collectorId);
        WasteTypeEntity wasteType = wasteTypeRepository.findById(wasteTypeId)
                .orElseThrow(() -> new AppException("Waste type not found", HttpStatus.NOT_FOUND));

        if (linkRepository.existsByCollector_IdAndWasteType_Id(collectorId, wasteTypeId)) {
            throw new AppException("This collector already handles this waste type", HttpStatus.BAD_REQUEST);
        }
        if (wasteType.isRequiresSpecialLicense() && !collector.isSpecialLicense()) {
            throw new AppException(
                    "This waste type needs a special licence and the collector does not hold one",
                    HttpStatus.BAD_REQUEST);
        }
        CollectorWasteTypeEntity link = new CollectorWasteTypeEntity();
        link.setCollector(collector);
        link.setWasteType(wasteType);
        return linkMapper.toDto(linkRepository.save(link));
    }

    // Remove the link between a collector and a waste type
    @Override
    @Transactional
    public CollectorWasteTypeDto removeWasteType(long collectorId, long wasteTypeId) {
        CollectorWasteTypeEntity link = linkRepository
                .findByCollector_IdAndWasteType_Id(collectorId, wasteTypeId)
                .orElseThrow(() -> new AppException(
                        "This collector does not handle that waste type", HttpStatus.NOT_FOUND));
        CollectorWasteTypeDto dto = linkMapper.toDto(link);    // copy to return
        linkRepository.delete(link);
        return dto;
    }

    private CollectorEntity findCollector(long collectorId) {
        return collectorRepository.findById(collectorId)
                .orElseThrow(() -> new AppException("Collector not found", HttpStatus.NOT_FOUND));
    }
}
