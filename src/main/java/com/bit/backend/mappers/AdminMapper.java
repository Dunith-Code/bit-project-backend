package com.bit.backend.mappers;

import com.bit.backend.dtos.AdminDto;
import com.bit.backend.dtos.StatusDto;
import com.bit.backend.entities.AdminEntity;
import com.bit.backend.entities.StatusEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// Converts AdminEntity <-> AdminDto (MapStruct generates the code)
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface AdminMapper {

    StatusDto toStatusDto(StatusEntity entity);

    // The user account is flattened into id, login and name
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userLogin", source = "user.login")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    AdminDto toDto(AdminEntity entity);

    List<AdminDto> toDtoList(List<AdminEntity> entities);

    // User and status are loaded by the service
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    AdminEntity toEntity(AdminDto dto);
}
