package com.nexora.bank.customer_service.controller.user;

import com.nexora.bank.customer_service.dto.user.response.UserDashboardResponseDto;
import com.nexora.bank.customer_service.service.UserDashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Tag(name = "User dashboard", description = "User dashboard management APIs")
@Controller
@RequiredArgsConstructor
@Validated
public class UserDashboardController {

    private final UserDashboardService userDashboardService;

    @QueryMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public UserDashboardResponseDto getUserDashboard(
            @AuthenticationPrincipal(expression = "id") Long userId) {
        return userDashboardService.getUserDashboard(userId);
    }
}
