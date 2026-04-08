package com.nexora.bank.transaction_service.common.constants.cache;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RedisConstants {

    public static final String BLACKLIST_PREFIX = "blacklist:token:";
}
