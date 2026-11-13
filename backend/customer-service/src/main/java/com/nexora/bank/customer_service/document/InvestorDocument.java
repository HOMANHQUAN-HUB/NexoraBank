package com.nexora.bank.customer_service.document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Document(indexName = "nexora-investors")
public class InvestorDocument {

    @Id
    private Long investorId;

    @MultiField(
            mainField = @Field(type = FieldType.Text),
            otherFields = {
                    @InnerField(
                            suffix = "keyword",
                            type = FieldType.Keyword
                    )
            }
    )
    private String fullName;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Date, format = DateFormat.date)
    private LocalDate dateOfBirth;

    @Field(type = FieldType.Keyword)
    private String email;

    @Field(type = FieldType.Keyword)
    private String postCode;

    @Field(type = FieldType.Long)
    private List<Long> accountIds;

    @Field(type = FieldType.Boolean)
    private Boolean hasActiveAccount;
}