package com.nexora.bank.api_gateway.constants.cache;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RedisConstants {

    public static final String BLACKLIST_PREFIX = "blacklist:token:";
}
