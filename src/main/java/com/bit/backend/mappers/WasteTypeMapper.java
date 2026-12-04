package com.bit.backend.mappers;

import com.bit.backend.dtos.WasteTypeDto;
import com.bit.backend.entities.WasteTypeEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

import java.util.List;

/** MapStruct generates the implementation at build time */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface WasteTypeMapper {

    WasteTypeDto toDto(WasteTypeEntity entity);     // Entity -> DTO

    List<WasteTypeDto> toDtoList(List<WasteTypeEntity> entities);

    WasteTypeEntity toEntity(WasteTypeDto dto);     // DTO -> Entity
}
