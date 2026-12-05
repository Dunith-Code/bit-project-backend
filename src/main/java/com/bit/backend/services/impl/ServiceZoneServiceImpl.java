package com.bit.backend.services.impl;

import com.bit.backend.dtos.ServiceZoneDto;
import com.bit.backend.entities.ServiceZoneEntity;
import com.bit.backend.entities.StatusEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.ServiceZoneMapper;
import com.bit.backend.repositories.ServiceZoneRepository;
import com.bit.backend.repositories.StatusRepository;
import com.bit.backend.services.ServiceZoneServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceZoneServiceImpl implements ServiceZoneServiceI {

    private static final Sort BY_NAME = Sort.by("zoneName");

    private final ServiceZoneRepository zoneRepository;
    private final StatusRepository statusRepository;
    private final ServiceZoneMapper zoneMapper;

    public ServiceZoneServiceImpl(ServiceZoneRepository zoneRepository,
                               StatusRepository statusRepository,
                               ServiceZoneMapper zoneMapper) {
        this.zoneRepository = zoneRepository;
        this.statusRepository = statusRepository;
        this.zoneMapper = zoneMapper;
    }

    /** Create - name required, unique, and within length */
    @Override
    @Transactional
    public ServiceZoneDto addZone(ServiceZoneDto dto) {
        validate(dto);                      // already an INSERT
        if (zoneRepository.existsByZoneNameIgnoreCase(dto.getZoneName().trim())) {
            throw new AppException("A zone with this name already exists", HttpStatus.BAD_REQUEST);
        }
        ServiceZoneEntity entity = zoneMapper.toEntity(dto);
        entity.setId(null);
        entity.setZoneName(dto.getZoneName().trim());
        entity.setStatus(resolveStatus(dto));

        ServiceZoneEntity saved = zoneRepository.save(entity);
        if (saved.getZoneCode() == null || saved.getZoneCode().isBlank()) {
            saved.setZoneCode(String.format("ZONE-%03d", saved.getId()));
            saved = zoneRepository.save(saved);
        }
        return zoneMapper.toDto(saved);
    }

    // all zones, sorted by name
    @Override
    public List<ServiceZoneDto> getAllZones() {
        return zoneMapper.toDtoList(zoneRepository.findAll(BY_NAME));
    }

    // Active zones only, sorted by name
    @Override
    public ServiceZoneDto getZoneById(long id) {
        return zoneMapper.toDto(find(id));
    }

    @Override
    public List<ServiceZoneDto> getActivateZones() {
        return zoneMapper.toDtoList(zoneRepository.findByStatus_Name("Active", BY_NAME));
    }

    // Update - a zone may keep its own name
    @Override
    @Transactional
    public ServiceZoneDto updateZone(long id, ServiceZoneDto dto) {
        validate(dto);
        ServiceZoneEntity existing = find(id);
        if (zoneRepository.existsByZoneNameIgnoreCaseAndIdNot(dto.getZoneName().trim(), id)) {
            throw new AppException("A zone with this name already exists", HttpStatus.BAD_REQUEST);
        }
        existing.setZoneName(dto.getZoneName().trim());
        existing.setCity(dto.getCity());
        existing.setDescription(dto.getDescription());
        existing.setStatus(resolveStatus(dto));
        return zoneMapper.toDto(zoneRepository.save(existing));
    }

    // Delete - refused if other records still use this zone
    @Override
    @Transactional
    public ServiceZoneDto deleteZone(long id) {
        ServiceZoneEntity existing = find(id);
        ServiceZoneDto dto = zoneMapper.toDto(existing);
        try {
            zoneRepository.delete(existing);
            zoneRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new AppException(
                    "This zone is used by other records. Set it to Inactive instead of deleting.",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    private ServiceZoneEntity find(long id) {
        return zoneRepository.findById(id)
                .orElseThrow(() -> new AppException("Zone not found", HttpStatus.NOT_FOUND));
    }

    private void validate(ServiceZoneDto dto) {
        if (dto.getZoneName() == null || dto.getZoneName().isBlank()) {
            throw new AppException("Zone name is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getZoneName().trim().length() > 100) {
            throw new AppException("Zone name must be 100 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getCity() != null && dto.getCity().length() > 100) {
            throw new AppException("City must be 100 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getDescription() != null && dto.getDescription().length() > 255) {
            throw new AppException("Description must be 255 characters or less", HttpStatus.BAD_REQUEST);
        }
    }

    private StatusEntity resolveStatus(ServiceZoneDto dto) {
        if (dto.getStatus() == null || dto.getStatus().getId() == null) {
            throw new AppException("Status is required", HttpStatus.BAD_REQUEST);
        }
        return statusRepository.findById(dto.getStatus().getId())
                .orElseThrow(() -> new AppException("Status not found", HttpStatus.BAD_REQUEST));
    }
}


