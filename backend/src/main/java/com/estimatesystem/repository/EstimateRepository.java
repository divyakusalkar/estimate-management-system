package com.estimatesystem.repository;

import com.estimatesystem.entity.Estimate;
import org.springframework.lang.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface EstimateRepository extends JpaRepository<Estimate, Long> {
    
    /**
     * Find all estimates with pagination
     */
    @NonNull
    Page<Estimate> findAll(@NonNull Pageable pageable);
    
    /**
     * Search estimates by chain ID or brand name
     */
    @Query("SELECT e FROM Estimate e WHERE LOWER(e.chainId) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.brandName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Estimate> searchEstimates(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    /**
     * Filter estimates by delivery date range
     */
    @Query("SELECT e FROM Estimate e WHERE e.deliveryDate BETWEEN :startDate AND :endDate")
    Page<Estimate> filterByDateRange(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate, 
                                      Pageable pageable);
    
    /**
     * Combined search and filter
     */
    @Query("SELECT e FROM Estimate e WHERE " +
           "(LOWER(e.chainId) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.brandName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND e.deliveryDate BETWEEN :startDate AND :endDate")
    Page<Estimate> searchAndFilter(@Param("searchTerm") String searchTerm,
                                    @Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate,
                                    Pageable pageable);
    
    /**
     * Find estimate by ID
     */
    @NonNull
    Optional<Estimate> findById(@NonNull Long id);
    
    /**
     * Find estimates by chain ID
     */
    Page<Estimate> findByChainId(String chainId, Pageable pageable);
}
