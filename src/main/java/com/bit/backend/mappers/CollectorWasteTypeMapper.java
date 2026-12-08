package com.bit.backend.mappers;

import com.bit.backend.dtos.CollectorWasteTypeDto;
import com.bit.backend.entities.CollectorWasteTypeEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// Flattens the link row into ids and the waste type details
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CollectorWasteTypeMapper {

    @Mapping(target = "collectorId", source = "collector.id")
    @Mapping(target = "wasteTypeId", source = "wasteType.id")
    @Mapping(target = "typeName", source = "wasteType.typeName")
    @Mapping(target = "hazardLevel", source = "wasteType.hazardLevel")
    @Mapping(target = "requiresSpecialLicense", source = "wasteType.requiresSpecialLicense")
    CollectorWasteTypeDto toDto(CollectorWasteTypeEntity entity);

    List<CollectorWasteTypeDto> toDtoList(List<CollectorWasteTypeEntity> entities);
}
