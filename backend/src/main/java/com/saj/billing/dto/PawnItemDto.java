package com.saj.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PawnItemDto {

    @NotBlank(message = "Item type is required (GOLD / SILVER)")
    private String itemType;

    @NotBlank(message = "Description is required")
    private String description;

    private String purity;

    @NotNull(message = "Item count is required")
    @Min(value = 1, message = "Item count must be at least 1")
    private Integer itemCount;

    @NotNull(message = "Gross weight is required")
    @DecimalMin(value = "0.001", message = "Gross weight must be positive")
    private BigDecimal grossWeight;

    @NotNull(message = "Net weight is required")
    @DecimalMin(value = "0.001", message = "Net weight must be positive")
    private BigDecimal netWeight;

    public PawnItemDto() {}

    public PawnItemDto(String itemType, String description, String purity, Integer itemCount, BigDecimal grossWeight, BigDecimal netWeight) {
        this.itemType = itemType;
        this.description = description;
        this.purity = purity;
        this.itemCount = itemCount;
        this.grossWeight = grossWeight;
        this.netWeight = netWeight;
    }

    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPurity() { return purity; }
    public void setPurity(String purity) { this.purity = purity; }

    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }

    public BigDecimal getGrossWeight() { return grossWeight; }
    public void setGrossWeight(BigDecimal grossWeight) { this.grossWeight = grossWeight; }

    public BigDecimal getNetWeight() { return netWeight; }
    public void setNetWeight(BigDecimal netWeight) { this.netWeight = netWeight; }
}

