package com.nexora.bank.product_service.mapper;

import com.nexora.bank.product_service.dto.discount.sim.response.SimDiscountResponseDto;
import com.nexora.bank.product_service.entity.discount.SimDiscount;
import com.nexora.bank.product_service.enums.DiscountStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {
                DiscountStatus.class
        }
)
public interface DiscountMapper {

    /**
     * Entity -> DTO (READ)
     */
    @Mapping(target = "simId", source = "sim.id")
    SimDiscountResponseDto toDto(SimDiscount simDiscount);
}
