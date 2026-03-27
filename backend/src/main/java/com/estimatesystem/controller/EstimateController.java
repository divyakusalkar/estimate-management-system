package com.estimatesystem.controller;

import com.estimatesystem.dto.ApiResponse;
import com.estimatesystem.dto.EstimateDTO;
import com.estimatesystem.dto.PaginatedResponse;
import com.estimatesystem.service.EstimateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/estimates")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class EstimateController {
    
    private final EstimateService estimateService;
    
    /**
     * Get all estimates with pagination
     */
    @GetMapping
    public ResponseEntity<?> getAllEstimates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "estimateId") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        log.info("GET /estimates - Fetching all estimates");
        try {
            String directionUpper = direction != null ? direction.toUpperCase() : "DESC";
            @SuppressWarnings("null")
            Sort.Direction sortDirection = Sort.Direction.fromString(directionUpper);
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
            PaginatedResponse<EstimateDTO> response = estimateService.getAllEstimates(pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Estimates retrieved successfully"));
        } catch (Exception e) {
            log.error("Error fetching estimates", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_SERVER_ERROR", e.getMessage()));
        }
    }
    
    /**
     * Search estimates by chain ID or brand name
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchEstimates(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /estimates/search - Searching estimates with term: {}", searchTerm);
        try {
            Pageable pageable = PageRequest.of(page, size);
            PaginatedResponse<EstimateDTO> response = estimateService.searchEstimates(searchTerm, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Estimates retrieved successfully"));
        } catch (Exception e) {
            log.error("Error searching estimates", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_SERVER_ERROR", e.getMessage()));
        }
    }
    
    /**
     * Filter estimates by date range
     */
    @GetMapping("/filter")
    public ResponseEntity<?> filterByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /estimates/filter - Filtering estimates by date range");
        try {
            Pageable pageable = PageRequest.of(page, size);
            PaginatedResponse<EstimateDTO> response = estimateService.filterByDateRange(startDate, endDate, pageable);
            return ResponseEntity.ok(ApiResponse.success(response, "Estimates retrieved successfully"));
        } catch (Exception e) {
            log.error("Error filtering estimates", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        }
    }
    
    /**
     * Get estimate by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getEstimateById(@PathVariable Long id) {
        log.info("GET /estimates/{} - Fetching estimate by ID", id);
        try {
            EstimateDTO estimate = estimateService.getEstimateById(id);
            return ResponseEntity.ok(ApiResponse.success(estimate, "Estimate retrieved successfully"));
        } catch (Exception e) {
            log.error("Error fetching estimate", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }
    
    /**
     * Create a new estimate
     */
    @PostMapping
    public ResponseEntity<?> createEstimate(@Valid @RequestBody EstimateDTO estimateDTO) {
        log.info("POST /estimates - Creating new estimate for chain: {}", estimateDTO.getChainId());
        try {
            EstimateDTO createdEstimate = estimateService.createEstimate(estimateDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(createdEstimate, "Estimate created successfully"));
        } catch (Exception e) {
            log.error("Error creating estimate", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        }
    }
    
    /**
     * Update an estimate
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEstimate(@PathVariable Long id, @Valid @RequestBody EstimateDTO estimateDTO) {
        log.info("PUT /estimates/{} - Updating estimate", id);
        try {
            EstimateDTO updatedEstimate = estimateService.updateEstimate(id, estimateDTO);
            return ResponseEntity.ok(ApiResponse.success(updatedEstimate, "Estimate updated successfully"));
        } catch (Exception e) {
            log.error("Error updating estimate", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        }
    }
    
    /**
     * Delete an estimate
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEstimate(@PathVariable Long id) {
        log.info("DELETE /estimates/{} - Deleting estimate", id);
        try {
            estimateService.deleteEstimate(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Estimate deleted successfully"));
        } catch (Exception e) {
            log.error("Error deleting estimate", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }
}
