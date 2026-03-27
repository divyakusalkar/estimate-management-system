package com.estimatesystem.repository;

import com.estimatesystem.entity.EstimateLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstimateLineItemRepository extends JpaRepository<EstimateLineItem, Long> {
    
    /**
     * Find all services by estimate ID
     */
    List<EstimateLineItem> findByEstimateEstimateId(Long estimateId);
    
    /**
     * Delete all services by estimate ID
     */
    void deleteByEstimateEstimateId(Long estimateId);
}
