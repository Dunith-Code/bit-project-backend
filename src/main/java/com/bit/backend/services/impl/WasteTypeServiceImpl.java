package com.bit.backend.services.impl;

import com.bit.backend.dtos.WasteTypeDto;
import com.bit.backend.entities.WasteTypeEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.WasteTypeMapper;
import com.bit.backend.repositories.WasteTypeRepository;
import com.bit.backend.services.WasteTypeServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//** Business rules for waste types */
@Service
public class WasteTypeServiceImpl implements WasteTypeServiceI {

    private final WasteTypeRepository wasteTypeRepository;
    private final WasteTypeMapper wasteTypeMapper;

    public WasteTypeServiceImpl(WasteTypeRepository wasteTypeRepository,
                                WasteTypeMapper wasteTypeMapper) {
        this.wasteTypeRepository = wasteTypeRepository;
        this.wasteTypeMapper = wasteTypeMapper;
    }

    //** Create - name required and unique, hazard level normalized */
    @Override
    @Transactional
    public WasteTypeDto addWasteType(WasteTypeDto dto) {
        validate(dto);
        String name = dto.getTypeName().trim();
        if (wasteTypeRepository.existsByTypeNameIgnoreCase(name)) {
            throw new AppException("A waste type with this name already exists", HttpStatus.BAD_REQUEST);
        }
        WasteTypeEntity entity = wasteTypeMapper.toEntity((dto));
        entity.setId(null);
        entity.setTypeName(name);
        entity.setHazardLevel(normalizeHazard(dto.getHazardLevel()));
        return wasteTypeMapper.toDto(wasteTypeRepository.save(entity));
    }

    @Override
    public List<WasteTypeDto> getAllWasteTypes() {
        return wasteTypeMapper.toDtoList(wasteTypeRepository.findAll());
    }

    @Override
    public WasteTypeDto getWasteTypeById(long id) {
        return wasteTypeMapper.toDto(find(id));
    }

    // Update - the waste type may keep its own name */
    @Override
    @Transactional
    public WasteTypeDto updateWasteType(long id, WasteTypeDto dto) {
        validate(dto);
        WasteTypeEntity existing = find(id);
        String name = dto.getTypeName().trim();
        if (wasteTypeRepository.existsByTypeNameIgnoreCaseAndIdNot(name, id)) {
            throw new AppException("A waste type with this name already exists", HttpStatus.BAD_REQUEST);
        }
        existing.setTypeName(name);
        existing.setDescription(dto.getDescription());
        existing.setHazardLevel(normalizeHazard(dto.getHazardLevel()));
        existing.setRequiresSpecialLicense(dto.isRequiresSpecialLicense());

        return wasteTypeMapper.toDto(wasteTypeRepository.save(existing));
    }

    // Delete - refused if reports, collectors or jobs still use this waste type */
    @Override
    @Transactional
    public WasteTypeDto deleteWasteType(long id) {
        WasteTypeEntity existing = find(id);
        WasteTypeDto dto = wasteTypeMapper.toDto(existing);
        try {
            wasteTypeRepository.delete(existing);
            wasteTypeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This waste type is used by other records and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    // help
    private WasteTypeEntity find(long id) {
        return wasteTypeRepository.findById(id)
                .orElseThrow(() -> new AppException("Waste type not found", HttpStatus.NOT_FOUND));
    }

    private void validate(WasteTypeDto dto) {
        if (dto.getTypeName() == null || dto.getTypeName().isBlank()) {
            throw new AppException("Waste type name is required", HttpStatus.BAD_REQUEST);
        }
    }

    /** Accept low/ medium/ high in any case */
    private String normalizeHazard(String level) {
        if (level == null || level.isBlank()) {
            return "Low";
        }

        return switch (level.trim().toLowerCase()) {
            case "low" -> "Low";
            case "medium" -> "Medium";
            case "high" -> "High";
            default -> throw new AppException("Hazard level must be Low, Medium or High", HttpStatus.BAD_REQUEST);
        };
    }
}
