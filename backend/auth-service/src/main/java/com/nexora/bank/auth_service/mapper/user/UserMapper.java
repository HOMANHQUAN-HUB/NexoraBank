package com.nexora.bank.auth_service.mapper.user;

import com.nexora.bank.auth_service.annotation.swagger.mapper.auth.IgnoreSystemFields;
import com.nexora.bank.auth_service.dto.auth.account.request.CreateAccountRequestDto;
import com.nexora.bank.auth_service.dto.user.response.UserInfoResponseDto;
import com.nexora.bank.auth_service.entity.user.User;
import com.nexora.bank.auth_service.enums.user.UserStatus;
import com.nexora.bank.auth_service.projection.user.UserProjection;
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
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "userStatus", expression = "java(UserStatus.ACTIVE)")
    User toEntity(CreateAccountRequestDto requestDto);

    UserInfoResponseDto projectionToDto(UserProjection userProjection);
}
