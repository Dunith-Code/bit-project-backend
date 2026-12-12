package com.bit.backend.mappers;

import com.bit.backend.dtos.CollectorZoneDto;
import com.bit.backend.entities.CollectorZoneEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// Flattens the link row into ids and the zone details
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CollectorZoneMapper {
    @Mapping(target = "collectorId", source = "collector.id")
    @Mapping(target = "zoneId", source = "zone.id")
    @Mapping(target = "zoneCode", source = "zone.zoneCode")
    @Mapping(target = "zoneName", source = "zone.zoneName")
    @Mapping(target = "city", source = "zone.city")
    CollectorZoneDto toDto(CollectorZoneEntity entity);

    List<CollectorZoneDto> toDtoList(List<CollectorZoneEntity> entities);
}
