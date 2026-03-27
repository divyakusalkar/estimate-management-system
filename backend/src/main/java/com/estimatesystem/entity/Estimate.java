package com.estimatesystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "estimates", indexes = {
    @Index(name = "idx_chain_id", columnList = "chain_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Estimate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "estimate_id")
    private Long estimateId;
    
    @Column(name = "chain_id", nullable = false, length = 50)
    private String chainId;
    
    @Column(name = "group_name", nullable = false, length = 100)
    private String groupName;
    
    @Column(name = "brand_name", nullable = false, length = 100)
    private String brandName;
    
    @Column(name = "zone_name", nullable = false, length = 100)
    private String zoneName;
    
    @Column(name = "delivery_date", nullable = false)
    private LocalDateTime deliveryDate;
    
    @Column(name = "delivery_details", columnDefinition = "TEXT")
    private String deliveryDetails;
    
    @Column(name = "total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "estimate", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<EstimateLineItem> services = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void calculateTotalCost() {
        if (services == null || services.isEmpty()) {
            this.totalCost = BigDecimal.ZERO;
        } else {
            this.totalCost = services.stream()
                    .map(EstimateLineItem::getTotalCost)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
}
