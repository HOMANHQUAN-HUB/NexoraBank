package com.nexora.bank.product_service.service.impl;

import com.nexora.bank.product_service.dto.common.PageResponse;
import com.nexora.bank.product_service.dto.sim.request.CreateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.request.UpdateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.response.SimResponseDto;
import com.nexora.bank.product_service.entity.Sim;
import com.nexora.bank.product_service.enums.SimStatus;
import com.nexora.bank.product_service.exception.ResourceNotFoundException;
import com.nexora.bank.product_service.mapper.SimMapper;
import com.nexora.bank.product_service.projection.SimProjection;
import com.nexora.bank.product_service.repository.SimRepository;
import com.nexora.bank.product_service.service.SimService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SimServiceImpl implements SimService {

    private final SimRepository simRepository;
    private final SimMapper simMapper;

    private SimProjection findSimProjectionById(Long simId){
        return simRepository.findSimProjectionById(simId)
                .orElseThrow(() -> new ResourceNotFoundException("Sim not found with id: " + simId));
    }

    private SimProjection findSimProjectionBySimNumber(String simNumber){
        return simRepository.findSimProjectionBySimNumber(simNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Sim not found with this number: " + simNumber));
    }

    private Sim findSimById(Long simId){
        return simRepository.findById(simId)
                .orElseThrow(() -> new ResourceNotFoundException("Sim not found with id: " + simId));
    }

    @Override
    @Cacheable(value = "allSims", key = "'all'")
    @Transactional(readOnly = true)
    public List<SimResponseDto> getAll() {
        return simMapper.projectionToDtoList(simRepository.findTop100SimProjections());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SimResponseDto> getPage(Pageable pageable) {
        return PageResponse.from(simRepository
                .findSimProjectionPage(pageable)
                .map(simMapper::projectionToDto)
        );
    }

    @Override
    //@Cacheable(value = "productById", key = "#simId")
    @Transactional(readOnly = true)
    public SimResponseDto getById(Long simId) {
        return simMapper.projectionToDto(findSimProjectionById(simId));
    }

    @Override
    //@Cacheable(value = "productById", key = "#simId")
    @Transactional(readOnly = true)
    public SimResponseDto getBySimNumber(String simNumber) {
        return simMapper.projectionToDto(findSimProjectionBySimNumber(simNumber));
    }

    /**
     * Flow:
     * 1. Map request to Entity.
     * 2. Set status & brand ID for new product.
     * 3. Save the new product and return response.
     *
     * @param userId
     * @param requestDto
     * @return
     */
    @Override
    @CacheEvict(value = "allSims", allEntries = true)
    @Transactional
    public SimResponseDto create(Long userId, CreateSimRequestDto requestDto) {
        Sim product = simMapper.toEntity(requestDto);

        product.setSimStatus(SimStatus.AVAILABLE);

        Sim savedSim = simRepository.save(product);

        log.info("Sim {} created successfully by {}.",
                savedSim.getId(),
                userId
        );

        return simMapper.toDto(savedSim);
    }

    /**
     * Flow:
     * 1. Find the product by its ID.
     * 2. Map updated fields from request to entity.
     * 3. Save the updated product and return response.
     *
     * @param userId
     * @param simId
     * @param requestDto
     * @return
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "productById", key = "#simId"),
            @CacheEvict(value = "allSims", allEntries = true)
    })
    @Transactional
    public SimResponseDto update(Long userId, Long simId, UpdateSimRequestDto requestDto) {
        Sim existingSim = findSimById(simId);

        simMapper.updateEntityFromDto(requestDto, existingSim);

        Sim updatedSim = simRepository.save(existingSim);

        log.info("Sim {} updated successfully by {}.",
                updatedSim.getId(),
                userId
        );

        return simMapper.toDto(updatedSim);
    }

    /**
     * Flow:
     * 1. Find the product by its ID.
     * 2. Soft-delete: Set status to SUSPENDED and record deletedBy/deletedAt.
     * 3. Save the updated product and return response.
     *
     * @param userId
     * @param simId
     * @return
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "productById", key = "#simId"),
            @CacheEvict(value = "allSims", allEntries = true)
    })
    @Transactional
    public SimResponseDto softDelete(Long userId, Long simId) {
        Sim existingSim = findSimById(simId);

        existingSim.softDelete(userId);

        Sim savedSim = simRepository.save(existingSim);

        log.info("Sim's status {} updated successfully by {}. Status: {}",
                savedSim.getId(),
                userId,
                savedSim.getSimStatus()
        );

        return simMapper.toDto(savedSim);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "productById", key = "#simId"),
            @CacheEvict(value = "allSims", allEntries = true)
    })
    @Transactional
    public void delete(Long userId, Long simId) {
        log.warn("WARNING: User {} is deleting product {}!",
                userId,
                simId
        );

        simRepository.delete(findSimById(simId));

        log.info("Sim deleted: id={}", simId);
    }
}
