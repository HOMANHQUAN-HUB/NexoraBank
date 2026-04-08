package com.nexora.bank.transaction_service.mapper.purchaseDetail;

import com.nexora.bank.transaction_service.entity.Purchase;
import com.nexora.bank.transaction_service.entity.purchaseDetail.SimPurchase;
import com.nexora.bank.transaction_service.enums.Carrier;
import com.nexora.bank.transaction_service.enums.Type;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SimPurchaseMapper {

    /**
     * DTO -> Entity (CREATE)
     */
    @Mapping(target = "id", ignore = true)
    SimPurchase toSimPurchaseEntity(
            String simNumber,
            String serialNumber,
            Carrier carrier,
            Type type,
            Purchase purchase
    );
}
