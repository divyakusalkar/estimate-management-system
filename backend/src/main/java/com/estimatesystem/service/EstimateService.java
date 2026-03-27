package com.estimatesystem.service;

import com.estimatesystem.dto.EstimateDTO;
import com.estimatesystem.dto.PaginatedResponse;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;

public interface EstimateService {
    
    /**
     * Get all estimates with pagination
     */
    PaginatedResponse<EstimateDTO> getAllEstimates(Pageable pageable);
    
    /**
     * Search estimates by chain ID or brand name
     */
    PaginatedResponse<EstimateDTO> searchEstimates(String searchTerm, Pageable pageable);
    
    /**
     * Filter estimates by delivery date range
     */
    PaginatedResponse<EstimateDTO> filterByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Combined search and filter
     */
    PaginatedResponse<EstimateDTO> searchAndFilter(String searchTerm, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Get estimate by ID
     */
    EstimateDTO getEstimateById(Long id);
    
    /**
     * Create a new estimate
     */
    EstimateDTO createEstimate(EstimateDTO estimateDTO);
    
    /**
     * Update an existing estimate
     */
    EstimateDTO updateEstimate(Long id, EstimateDTO estimateDTO);
    
    /**
     * Delete an estimate
     */
    void deleteEstimate(Long id);
}
