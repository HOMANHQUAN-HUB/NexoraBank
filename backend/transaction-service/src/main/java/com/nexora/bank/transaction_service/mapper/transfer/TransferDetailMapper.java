package com.nexora.bank.transaction_service.mapper.transfer;

import com.nexora.bank.transaction_service.dto.transfer.request.CreateTransferDetailRequestDto;
import com.nexora.bank.transaction_service.entity.transfer.TransferDetail;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface TransferDetailMapper {

    @Mapping(target = "transferStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    TransferDetail toEntity(CreateTransferDetailRequestDto requestDto);
}
