package com.nexora.bank.customer_service.mapper.userProfile;

import com.nexora.bank.customer_service.annotation.swagger.mapper.auth.IgnoreSystemFields;
import com.nexora.bank.customer_service.dto.user.request.UserRegisterRequestDto;
import com.nexora.bank.customer_service.entity.user.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserProfileMapper {

    @IgnoreSystemFields
    UserProfile toEntity(UserRegisterRequestDto requestDto);
}
