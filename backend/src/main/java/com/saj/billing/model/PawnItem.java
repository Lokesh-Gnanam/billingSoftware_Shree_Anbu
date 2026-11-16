package com.saj.billing.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pawn_items")
public class PawnItem {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id", nullable = false)
    @JsonBackReference
    private PawnBill pawnBill;

    @Column(name = "item_type", length = 20, nullable = false)
    private String itemType; // GOLD or SILVER

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "purity", length = 50)
    private String purity; // 22K, 24K, 925, etc.

    @Column(name = "item_count", nullable = false)
    private Integer itemCount;

    @Column(name = "gross_weight", precision = 10, scale = 3, nullable = false)
    private BigDecimal grossWeight;

    @Column(name = "net_weight", precision = 10, scale = 3, nullable = false)
    private BigDecimal netWeight;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public PawnItem() {}

    public PawnItem(String id, String itemType, String description, String purity, Integer itemCount, BigDecimal grossWeight, BigDecimal netWeight) {
        this.id = id;
        this.itemType = itemType;
        this.description = description;
        this.purity = purity;
        this.itemCount = itemCount;
        this.grossWeight = grossWeight;
        this.netWeight = netWeight;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public PawnBill getPawnBill() { return pawnBill; }
    public void setPawnBill(PawnBill pawnBill) { this.pawnBill = pawnBill; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

