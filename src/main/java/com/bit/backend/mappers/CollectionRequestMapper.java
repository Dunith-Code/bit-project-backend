package com.bit.backend.mappers;

import com.bit.backend.dtos.CollectionRequestDto;
import com.bit.backend.dtos.StatusDto;
import com.bit.backend.entities.CollectionRequestEntity;
import com.bit.backend.entities.StatusEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// Converts CollectionRequestEntity <-> CollectionRequestDto (MapStruct generates the code)
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CollectionRequestMapper {

    StatusDto toStatusDto(StatusEntity entity);

    // Customer and zone are flattened into ids and names
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "zoneId", source = "zone.id")
    @Mapping(target = "zoneName", source = "zone.zoneName")
    CollectionRequestDto toDto(CollectionRequestEntity entity);

    List<CollectionRequestDto> toDtoList(List<CollectionRequestEntity> entities);

    // Customer, zone and status are loaded by the service
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "zone", ignore = true)
    @Mapping(target = "status", ignore = true)
    CollectionRequestEntity toEntity(CollectionRequestDto dto);
}
