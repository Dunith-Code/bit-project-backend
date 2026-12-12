package com.bit.backend.mappers;

import com.bit.backend.dtos.CustomerDto;
import com.bit.backend.dtos.StatusDto;
import com.bit.backend.entities.CustomerEntity;
import com.bit.backend.entities.StatusEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/** Converts CustomerEntity <-> CustomerDto
 * (MapStruct generates the code)
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CustomerMapper {
    StatusDto toStatusDto(StatusEntity entity);

    // User and zone are flattened into ids and names
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userLogin", source = "user.login")
    @Mapping(target = "zoneId", source = "zone.id")
    @Mapping(target = "zoneName", source = "zone.zoneName")
    CustomerDto toDto(CustomerEntity entity);

    List<CustomerDto> toDtoList(List<CustomerEntity> entities);

    // User, zone and status are loaded by the service; eco points are never copied in
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "zone", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "ecoPoints", ignore = true)

    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    CustomerEntity toEntity(CustomerDto dto);
}
