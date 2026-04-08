package com.nexora.bank.transaction_service.annotations.swagger.crud;

//import com.nexora.bank.product_service.dto.sim.response.SimResponseDto;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
        //@ApiResponse(responseCode = "200", description = "Success",
                //content = @Content(schema = @Schema(implementation = SimResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid parameter"),
        @ApiResponse(responseCode = "404", description = "Resource not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
})
@AuthApiResponse
public @interface PutAndPatchApiResponse {
}
