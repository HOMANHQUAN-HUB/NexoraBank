package com.nexora.bank.auth_service.mapper;

import com.nexora.bank.auth_service.annotation.swagger.mapper.auth.IgnoreSystemFields;
import com.nexora.bank.auth_service.dto.auth.register.request.UserRegisterRequestDto;
import com.nexora.bank.auth_service.entity.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserProfileMapper {

    @IgnoreSystemFields
    @Mapping(target = "user", ignore = true)
    UserProfile toEntity(UserRegisterRequestDto requestDto);
}
