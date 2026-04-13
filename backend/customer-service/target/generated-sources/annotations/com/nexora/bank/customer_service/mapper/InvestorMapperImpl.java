package com.nexora.bank.customer_service.mapper;

import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.projection.InvestorProjection;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-12T20:37:19+0700",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class InvestorMapperImpl implements InvestorMapper {

    @Override
    public InvestorResponseDto projectionToDto(InvestorProjection investorProjection) {
        if ( investorProjection == null ) {
            return null;
        }

        InvestorResponseDto.InvestorResponseDtoBuilder investorResponseDto = InvestorResponseDto.builder();

        investorResponseDto.id( investorProjection.getId() );
        investorResponseDto.givenName( investorProjection.getGivenName() );
        investorResponseDto.surname( investorProjection.getSurname() );
        investorResponseDto.status( investorProjection.getStatus() );
        investorResponseDto.dateOfBirth( investorProjection.getDateOfBirth() );
        investorResponseDto.email( investorProjection.getEmail() );
        investorResponseDto.postCode( investorProjection.getPostCode() );
        investorResponseDto.activeAccountCount( investorProjection.getActiveAccountCount() );

        investorResponseDto.fullName( investorProjection.getGivenName() + " " + investorProjection.getSurname() );

        return investorResponseDto.build();
    }
}
