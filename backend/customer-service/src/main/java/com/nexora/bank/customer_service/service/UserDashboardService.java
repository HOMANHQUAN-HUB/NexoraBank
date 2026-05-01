package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.user.response.UserDashboardResponseDto;

public interface UserDashboardService {

    UserDashboardResponseDto getUserDashboard(Long userId);
}
