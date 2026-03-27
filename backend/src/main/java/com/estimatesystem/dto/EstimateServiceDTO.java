package com.estimatesystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstimateServiceDTO {
    
    private Long id;
    
    @NotBlank(message = "Service Name is required")
    @Size(min = 1, max = 100, message = "Service Name must be between 1 and 100 characters")
    private String serviceName;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;
    
    @NotNull(message = "Cost per Unit is required")
    @DecimalMin(value = "0.01", message = "Cost per Unit must be greater than 0")
    private BigDecimal costPerUnit;
    
    private BigDecimal totalCost;
}
