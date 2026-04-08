package com.nexora.bank.product_service.mapper;

import com.nexora.bank.product_service.annotations.swagger.mapper.product.IgnoreSystemFields;
import com.nexora.bank.product_service.dto.sim.request.CreateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.request.UpdateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.response.SimResponseDto;
import com.nexora.bank.product_service.entity.Sim;
import com.nexora.bank.product_service.enums.SimStatus;
import com.nexora.bank.product_service.projection.SimProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {
                SimStatus.class
        }
)
public interface SimMapper {

    /**
     * Entity -> DTO (READ)
     */
    @Mapping(target = "discountPercent", ignore = true)
    @Mapping(target = "maxDiscountAmount", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "endedAt", ignore = true)
    SimResponseDto toDto(Sim sim);
    List<SimResponseDto> toDtoList(List<Sim> sims);

    /**
     * Projection -> DTO (READ)
     */
    SimResponseDto projectionToDto(SimProjection simProjection);
    List<SimResponseDto> projectionToDtoList(List<SimProjection> simProjections);

    /**
     * DTO -> Entity (CREATE)
     */
    @IgnoreSystemFields
    @Mapping(target = "simStatus", ignore = true)
    @Mapping(target = "simDiscount", ignore = true)
    Sim toEntity(CreateSimRequestDto requestDto);

    /**
     * DTO -> Entity (UPDATE)
     */
    @IgnoreSystemFields
    @Mapping(target = "simStatus", ignore = true)
    void updateEntityFromDto(UpdateSimRequestDto requestDto, @MappingTarget Sim sim);
}

