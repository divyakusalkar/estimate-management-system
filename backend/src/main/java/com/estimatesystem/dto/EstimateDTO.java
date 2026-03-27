package com.estimatesystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstimateDTO {
    
    private Long estimateId;
    
    @NotBlank(message = "Chain ID is required")
    @Size(min = 1, max = 50, message = "Chain ID must be between 1 and 50 characters")
    private String chainId;
    
    @NotBlank(message = "Group Name is required")
    @Size(min = 1, max = 100, message = "Group Name must be between 1 and 100 characters")
    private String groupName;
    
    @NotBlank(message = "Brand Name is required")
    @Size(min = 1, max = 100, message = "Brand Name must be between 1 and 100 characters")
    private String brandName;
    
    @NotBlank(message = "Zone Name is required")
    @Size(min = 1, max = 100, message = "Zone Name must be between 1 and 100 characters")
    private String zoneName;
    
    @NotNull(message = "Delivery Date is required")
    private LocalDateTime deliveryDate;
    
    private String deliveryDetails;
    
    private BigDecimal totalCost;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @NotEmpty(message = "At least one service is required")
    private List<EstimateServiceDTO> services;
}
