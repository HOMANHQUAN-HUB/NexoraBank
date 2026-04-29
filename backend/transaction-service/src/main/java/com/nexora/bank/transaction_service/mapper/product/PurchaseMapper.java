package com.nexora.bank.transaction_service.mapper.product;

import com.nexora.bank.transaction_service.annotations.swagger.mapper.product.IgnoreSystemFields;
import com.nexora.bank.transaction_service.dto.purchase.response.PurchaseResponseDto;
import com.nexora.bank.transaction_service.entity.product.Purchase;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import com.nexora.bank.transaction_service.projection.PurchaseProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {
                TransferStatus.class
        }
)
public interface PurchaseMapper {

    /**
     * Entity -> DTO (READ)
     */
    //PurchaseResponseDto toDto(Purchase purchase);

    /**
     * Projection -> DTO (READ)
     */
    /*
    PurchaseResponseDto projectionToDto(PurchaseProjection purchaseProjection);
    List<PurchaseResponseDto> projectionToDtoList(List<PurchaseProjection> purchaseProjections);
    */
    /**
     * DTO -> Entity (CREATE)
     */
    @IgnoreSystemFields
    @Mapping(target = "transferStatus", expression = "java(TransferStatus.SUCCESSFUL)")
    Purchase toPurchaseEntity(
            Long customerId,
            BigDecimal unitPrice,
            BigDecimal discountPercent,
            BigDecimal maxDiscountAmount,
            BigDecimal finalAmount
    );

    /**
     * DTO -> Entity (UPDATE)
     */
}
