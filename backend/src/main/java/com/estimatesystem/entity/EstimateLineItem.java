package com.estimatesystem.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "estimate_services")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstimateLineItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estimate_id", nullable = false)
    private Estimate estimate;
    
    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;
    
    @Column(name = "qty", nullable = false)
    private Integer quantity;
    
    @Column(name = "cost_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPerUnit;
    
    @Column(name = "total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;
    
    @PrePersist
    @PreUpdate
    public void calculateTotalCost() {
        if (this.quantity != null && this.costPerUnit != null) {
            this.totalCost = this.costPerUnit.multiply(new BigDecimal(this.quantity));
        }
    }
}
