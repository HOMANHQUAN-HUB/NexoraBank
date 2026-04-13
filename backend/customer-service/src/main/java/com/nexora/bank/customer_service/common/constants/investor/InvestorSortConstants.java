package com.nexora.bank.customer_service.common.constants.investor;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class InvestorSortConstants {

    public static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "givenName", "surname", "status", "dateOfBirth", "createdAt"
    );
    public static final String DEFAULT_SORT_FIELD = "id";
    public static final String DEFAULT_SORT_DIRECTION = "desc";
    public static final int MIN_PAGE = 0;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;
    public static final long MIN_ID = 1L;
}
