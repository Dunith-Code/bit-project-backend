package com.bit.backend.mappers;

import com.bit.backend.dtos.UserManageDto;
import com.bit.backend.entities.User;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// converts user entity
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface UserManageMapper {

    // never copy the password hash out, group fields are filled by the service
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "groupId", ignore = true)
    @Mapping(target = "groupName", ignore = true)
    UserManageDto toDto(User user);

    List<UserManageDto> toDtoList(List<User> users);

    // Id comes from the database, the password is hashed by the service
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    User toEntity(UserManageDto dto);
}
