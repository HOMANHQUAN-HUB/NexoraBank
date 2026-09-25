package com.nexora.bank.customer_service.batch.model;

import lombok.Data;

/**
 * 1-1 mapping với 1 dòng CSV input. Tất cả field để dạng String
 * vì ở bước Reader ta CHƯA validate/convert type - việc đó thuộc về Processor.
 * Nếu convert type ngay ở Reader (vd parse LocalDate), một dòng lỗi format
 * sẽ ném exception ngay tại read() và khó gom vào skip/reject list theo ý mình.
 */
@Data
public class InvestorCsvRecord {

    private String givenName;
    private String surname;
    private String dob;              // parse ở Processor -> LocalDate
    private String status;           // enum Status
    private String title;            // enum Title
    private String gender;           // enum Gender
    private String retirementAge;    // parse ở Processor -> Integer
    private String tfn;
    private String email;
    private String primaryPhone;
    private String bestContactMethod;
    private String nextContactMethod;
    private String mobile;
    private String secondPhone;

    // Address
    private String streetNumber;
    private String streetName1;
    private String streetName2;
    private String city;
    private String propertyName;
    private String district;
    private String postCode;

    // Account
    private String productId;        // optional, FK
    private String accountStartDate; // optional
}