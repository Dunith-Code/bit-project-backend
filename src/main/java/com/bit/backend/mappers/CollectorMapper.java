package com.bit.backend.mappers;

import com.bit.backend.dtos.CollectorDto;
import com.bit.backend.dtos.StatusDto;
import com.bit.backend.entities.CollectorEntity;
import com.bit.backend.entities.StatusEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/** Converts CollectorEntity
 * CollectorDto (MapStruct generates the code)
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CollectorMapper {

    StatusDto toStatusDto(StatusEntity entity);

    // The login account is flattened into userId and userLogin
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userLogin", source = "user.login")
    CollectorDto toDto(CollectorEntity entity);

    List<CollectorDto> toDtoList(List<CollectorEntity> entities);

    // User and status are loaded from the database by the service
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    CollectorEntity toEntity(CollectorDto dto);
}
