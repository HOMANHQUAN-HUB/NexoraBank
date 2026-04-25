package com.nexora.bank.customer_service.mapper.investor;

import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.projection.investor.InvestorProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface InvestorMapper {

    /**
     * Entity -> DTO (READ)
     */
    @Mapping(target = "fullName",
            expression = "java(investorProjection.getGivenName() + \" \" + investorProjection.getSurname())")
    InvestorResponseDto projectionToDto(InvestorProjection investorProjection);
}
