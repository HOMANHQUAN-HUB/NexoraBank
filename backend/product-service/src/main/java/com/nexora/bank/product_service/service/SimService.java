package com.nexora.bank.product_service.service;

import com.nexora.bank.product_service.dto.common.PageResponse;
import com.nexora.bank.product_service.dto.sim.request.CreateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.request.UpdateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.response.SimResponseDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SimService {

    List<SimResponseDto> getAll();
    PageResponse<SimResponseDto> getPage(Pageable pageable);
    SimResponseDto getById(Long simId);
    SimResponseDto getBySimNumber(String simNumber);
    SimResponseDto create(Long userId, CreateSimRequestDto request);
    SimResponseDto update(Long userId, Long simId, UpdateSimRequestDto request);
    SimResponseDto softDelete(Long userId, Long simId);
    void delete(Long userId, Long simId);
}
