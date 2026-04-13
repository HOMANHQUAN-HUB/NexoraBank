package com.nexora.bank.auth_service.mapper;

import com.nexora.bank.auth_service.annotation.swagger.mapper.auth.IgnoreSystemFields;
import com.nexora.bank.auth_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.auth_service.entity.User;
import com.nexora.bank.auth_service.enums.UserStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {
                UserStatus.class
        }
)
public interface UserMapper {

    @IgnoreSystemFields
    @Mapping(target = "userProfile", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "newPassword", ignore = true)
    @Mapping(target = "userStatus", expression = "java(UserStatus.ACTIVE)")
    User toEntity(UserRegisterRequestDto requestDto);
}
