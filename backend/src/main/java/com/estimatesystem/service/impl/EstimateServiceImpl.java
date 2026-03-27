package com.estimatesystem.service.impl;

import com.estimatesystem.dto.EstimateDTO;
import com.estimatesystem.dto.EstimateServiceDTO;
import com.estimatesystem.dto.PaginatedResponse;
import com.estimatesystem.entity.Estimate;
import com.estimatesystem.entity.EstimateLineItem;
import com.estimatesystem.exception.ResourceNotFoundException;
import com.estimatesystem.exception.ValidationException;
import com.estimatesystem.repository.EstimateRepository;
import com.estimatesystem.repository.EstimateLineItemRepository;
import com.estimatesystem.service.EstimateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EstimateServiceImpl implements EstimateService {
    
    private final EstimateRepository estimateRepository;
    private final EstimateLineItemRepository estimateLineItemRepository;
    
    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<EstimateDTO> getAllEstimates(Pageable pageable) {
        log.info("Fetching all estimates with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Estimate> page = estimateRepository.findAll(pageable);
        return PaginatedResponse.from(page.map(this::convertToDTO));
    }
    
    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<EstimateDTO> searchEstimates(String searchTerm, Pageable pageable) {
        log.info("Searching estimates with term: {}", searchTerm);
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllEstimates(pageable);
        }
        Page<Estimate> page = estimateRepository.searchEstimates(searchTerm, pageable);
        return PaginatedResponse.from(page.map(this::convertToDTO));
    }
    
    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<EstimateDTO> filterByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.info("Filtering estimates by date range: {} to {}", startDate, endDate);
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start date and end date are required for filtering");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        Page<Estimate> page = estimateRepository.filterByDateRange(startDate, endDate, pageable);
        return PaginatedResponse.from(page.map(this::convertToDTO));
    }
    
    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<EstimateDTO> searchAndFilter(String searchTerm, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.info("Searching and filtering estimates");
        if (startDate == null || endDate == null) {
            return searchEstimates(searchTerm, pageable);
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        Page<Estimate> page = estimateRepository.searchAndFilter(searchTerm, startDate, endDate, pageable);
        return PaginatedResponse.from(page.map(this::convertToDTO));
    }
    
    @Override
    @Transactional(readOnly = true)
    public EstimateDTO getEstimateById(Long id) {
        log.info("Fetching estimate with id: {}", id);
        if (id == null) {
            throw new ValidationException("Estimate id is required");
        }
        Estimate estimate = estimateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estimate not found with id: " + id));
        return convertToDTO(estimate);
    }
    
    @Override
    @Transactional
    public EstimateDTO createEstimate(EstimateDTO estimateDTO) {
        log.info("Creating new estimate for chain: {}", estimateDTO.getChainId());
        
        validateEstimateDTO(estimateDTO);
        
        Estimate estimate = new Estimate();
        estimate.setChainId(estimateDTO.getChainId());
        estimate.setGroupName(estimateDTO.getGroupName());
        estimate.setBrandName(estimateDTO.getBrandName());
        estimate.setZoneName(estimateDTO.getZoneName());
        estimate.setDeliveryDate(estimateDTO.getDeliveryDate());
        estimate.setDeliveryDetails(estimateDTO.getDeliveryDetails());
        
        // Save estimate first
        final Estimate savedEstimate = estimateRepository.save(estimate);
        
        // Add services
        if (estimateDTO.getServices() != null && !estimateDTO.getServices().isEmpty()) {
            List<EstimateLineItem> services = estimateDTO.getServices().stream()
                    .map(serviceDTO -> {
                        EstimateLineItem service = new EstimateLineItem();
                        service.setEstimate(savedEstimate);
                        service.setServiceName(serviceDTO.getServiceName());
                        service.setQuantity(serviceDTO.getQuantity());
                        service.setCostPerUnit(serviceDTO.getCostPerUnit());
                        service.calculateTotalCost();
                        return service;
                    })
                    .collect(Collectors.toList());
            
            @SuppressWarnings("null")
            List<EstimateLineItem> savedServices = (List<EstimateLineItem>) estimateLineItemRepository.saveAll(services);
            savedEstimate.setServices(savedServices);
        }
        
        // Calculate and update total cost
        savedEstimate.calculateTotalCost();
        final Estimate finalEstimate = estimateRepository.save(savedEstimate);
        
        log.info("Estimate created successfully with id: {}", finalEstimate.getEstimateId());
        return convertToDTO(finalEstimate);
    }
    
    @Override
    @Transactional
    public EstimateDTO updateEstimate(Long id, EstimateDTO estimateDTO) {
        log.info("Updating estimate with id: {}", id);

        if (id == null) {
            throw new ValidationException("Estimate id is required");
        }
        
        Estimate estimate = estimateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estimate not found with id: " + id));
        
        validateEstimateDTO(estimateDTO);
        
        estimate.setChainId(estimateDTO.getChainId());
        estimate.setGroupName(estimateDTO.getGroupName());
        estimate.setBrandName(estimateDTO.getBrandName());
        estimate.setZoneName(estimateDTO.getZoneName());
        estimate.setDeliveryDate(estimateDTO.getDeliveryDate());
        estimate.setDeliveryDetails(estimateDTO.getDeliveryDetails());
        
        // Remove old services
        estimateLineItemRepository.deleteByEstimateEstimateId(id);
        estimate.getServices().clear();
        
        // Add new services
        if (estimateDTO.getServices() != null && !estimateDTO.getServices().isEmpty()) {
            final Estimate finalEstimateForServices = estimate;
            List<EstimateLineItem> services = estimateDTO.getServices().stream()
                    .map(serviceDTO -> {
                        EstimateLineItem service = new EstimateLineItem();
                        service.setEstimate(finalEstimateForServices);
                        service.setServiceName(serviceDTO.getServiceName());
                        service.setQuantity(serviceDTO.getQuantity());
                        service.setCostPerUnit(serviceDTO.getCostPerUnit());
                        service.calculateTotalCost();
                        return service;
                    })
                    .collect(Collectors.toList());
            
            @SuppressWarnings("null")
            List<EstimateLineItem> savedServices = (List<EstimateLineItem>) estimateLineItemRepository.saveAll(services);
            estimate.setServices(savedServices);
        }
        
        // Calculate and update total cost
        estimate.calculateTotalCost();
        final Estimate updatedEstimate = estimateRepository.save(estimate);
        
        log.info("Estimate updated successfully with id: {}", id);
        return convertToDTO(updatedEstimate);
    }
    
    @Override
    @Transactional
    public void deleteEstimate(Long id) {
        log.info("Deleting estimate with id: {}", id);

        if (id == null) {
            throw new ValidationException("Estimate id is required");
        }
        
        final Estimate estimate = Objects.requireNonNull(
                estimateRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Estimate not found with id: " + id)));

        estimateRepository.delete(estimate);
        
        log.info("Estimate deleted successfully with id: {}", id);
    }
    
    /**
     * Convert Entity to DTO
     */
    private EstimateDTO convertToDTO(Estimate estimate) {
        EstimateDTO dto = new EstimateDTO();
        dto.setEstimateId(estimate.getEstimateId());
        dto.setChainId(estimate.getChainId());
        dto.setGroupName(estimate.getGroupName());
        dto.setBrandName(estimate.getBrandName());
        dto.setZoneName(estimate.getZoneName());
        dto.setDeliveryDate(estimate.getDeliveryDate());
        dto.setDeliveryDetails(estimate.getDeliveryDetails());
        dto.setTotalCost(estimate.getTotalCost());
        dto.setCreatedAt(estimate.getCreatedAt());
        dto.setUpdatedAt(estimate.getUpdatedAt());
        
        List<EstimateServiceDTO> serviceDTOs = estimate.getServices().stream()
                .map(service -> new EstimateServiceDTO(
                        service.getId(),
                        service.getServiceName(),
                        service.getQuantity(),
                        service.getCostPerUnit(),
                        service.getTotalCost()
                ))
                .collect(Collectors.toList());
        
        dto.setServices(serviceDTOs);
        return dto;
    }
    
    /**
     * Validate EstimateDTO
     */
    private void validateEstimateDTO(EstimateDTO estimateDTO) {
        if (estimateDTO.getServices() == null || estimateDTO.getServices().isEmpty()) {
            throw new ValidationException("At least one service is required");
        }
        
        for (EstimateServiceDTO serviceDTO : estimateDTO.getServices()) {
            if (serviceDTO.getQuantity() == null || serviceDTO.getQuantity() <= 0) {
                throw new ValidationException("Service quantity must be greater than 0");
            }
            if (serviceDTO.getCostPerUnit() == null || serviceDTO.getCostPerUnit().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Service cost per unit must be greater than 0");
            }
        }
    }
}
