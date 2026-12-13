package com.bit.backend.mappers;

import com.bit.backend.dtos.RequestWasteTypeDto;
import com.bit.backend.entities.RequestWasteTypeEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// Flattens the row into ids and the waste type details
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface RequestWasteTypeMapper {

    @Mapping(target = "requestId", source = "request.id")
    @Mapping(target = "wasteTypeId", source = "wasteType.id")
    @Mapping(target = "typeName", source = "wasteType.typeName")
    @Mapping(target = "hazardLevel", source = "wasteType.hazardLevel")
    @Mapping(target = "requiresSpecialLicense", source = "wasteType.requiresSpecialLicense")
    RequestWasteTypeDto toDto(RequestWasteTypeEntity entity);

    List<RequestWasteTypeDto> toDtoList(List<RequestWasteTypeEntity> entities);

}
