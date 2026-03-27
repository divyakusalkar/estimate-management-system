package com.estimatesystem.repository;

import com.estimatesystem.entity.EstimateService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstimateServiceRepository extends JpaRepository<EstimateService, Long> {
    
    /**
     * Find all services by estimate ID
     */
    List<EstimateService> findByEstimateEstimateId(Long estimateId);
    
    /**
     * Delete all services by estimate ID
     */
    void deleteByEstimateEstimateId(Long estimateId);
}
