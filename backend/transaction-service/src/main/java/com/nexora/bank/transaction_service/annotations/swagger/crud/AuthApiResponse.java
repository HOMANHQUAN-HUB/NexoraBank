package com.nexora.bank.transaction_service.annotations.swagger.crud;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({
        ElementType.METHOD,
        ElementType.ANNOTATION_TYPE
})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions"),
})
public @interface AuthApiResponse {
}
