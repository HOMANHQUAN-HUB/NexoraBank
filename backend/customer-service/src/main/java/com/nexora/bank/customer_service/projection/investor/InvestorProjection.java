package com.nexora.bank.customer_service.projection.investor;

import java.time.LocalDate;

public interface InvestorProjection {
    Long getId();
    String getGivenName();
    String getSurname();
    String getStatus();
    LocalDate getDateOfBirth();
    String getPostCode();
    Long getActiveAccountCount();
    String getEmail();
}
