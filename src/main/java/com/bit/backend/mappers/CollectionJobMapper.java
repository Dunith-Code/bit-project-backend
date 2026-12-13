package com.bit.backend.mappers;

import com.bit.backend.dtos.CollectionJobDto;
import com.bit.backend.dtos.StatusDto;
import com.bit.backend.entities.CollectionJobEntity;
import com.bit.backend.entities.StatusEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/** Entity -> DTO only; the service builds and updates entities itself. */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CollectionJobMapper {

    StatusDto toStatusDto(StatusEntity entity);

    // Related records are flattened into ids and names
    @Mapping(target = "requestId", source = "request.id")
    @Mapping(target = "requestCode", source = "request.requestCode")
    @Mapping(target = "customerName", source = "request.customer.fullName")
    @Mapping(target = "estimatedWeightKg", source = "request.estimatedWeightKg")
    @Mapping(target = "zoneId", source = "zone.id")
    @Mapping(target = "zoneName", source = "zone.zoneName")
    @Mapping(target = "wasteTypeId", source = "wasteType.id")
    @Mapping(target = "wasteTypeName", source = "wasteType.typeName")
    @Mapping(target = "collectorId", source = "collector.id")
    @Mapping(target = "collectorName", source = "collector.fullName")
    CollectionJobDto toDto(CollectionJobEntity entity);

    List<CollectionJobDto> toDtoList(List<CollectionJobEntity> entities);

}
