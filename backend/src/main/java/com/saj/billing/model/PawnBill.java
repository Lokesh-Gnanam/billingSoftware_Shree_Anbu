package com.saj.billing.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pawn_bills")
public class PawnBill {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "bill_id", length = 30, nullable = false, unique = true)
    private String billId;

    @Column(name = "pawn_number", length = 20, nullable = false, unique = true)
    private String pawnNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "pawn_date", nullable = false)
    private LocalDate pawnDate;

    @Column(name = "pawn_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal pawnAmount;

    @Column(name = "pawn_amount_words_tamil", nullable = false, columnDefinition = "TEXT")
    private String pawnAmountWordsTamil;

    @Column(name = "gross_weight_grams", precision = 10, scale = 3, nullable = false)
    private BigDecimal grossWeightGrams;

    @Column(name = "net_weight_grams", precision = 10, scale = 3, nullable = false)
    private BigDecimal netWeightGrams;

    @Column(name = "total_item_count", nullable = false)
    private Integer totalItemCount;

    @Column(name = "valuation", precision = 15, scale = 2, nullable = false)
    private BigDecimal valuation;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    @Column(name = "is_duplicate", nullable = false)
    private Boolean isDuplicate = false;

    @OneToMany(mappedBy = "pawnBill", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<PawnItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public PawnBill() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }

    public String getPawnNumber() { return pawnNumber; }
    public void setPawnNumber(String pawnNumber) { this.pawnNumber = pawnNumber; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public LocalDate getPawnDate() { return pawnDate; }
    public void setPawnDate(LocalDate pawnDate) { this.pawnDate = pawnDate; }

    public BigDecimal getPawnAmount() { return pawnAmount; }
    public void setPawnAmount(BigDecimal pawnAmount) { this.pawnAmount = pawnAmount; }

    public String getPawnAmountWordsTamil() { return pawnAmountWordsTamil; }
    public void setPawnAmountWordsTamil(String pawnAmountWordsTamil) { this.pawnAmountWordsTamil = pawnAmountWordsTamil; }

    public BigDecimal getGrossWeightGrams() { return grossWeightGrams; }
    public void setGrossWeightGrams(BigDecimal grossWeightGrams) { this.grossWeightGrams = grossWeightGrams; }

    public BigDecimal getNetWeightGrams() { return netWeightGrams; }
    public void setNetWeightGrams(BigDecimal netWeightGrams) { this.netWeightGrams = netWeightGrams; }

    public Integer getTotalItemCount() { return totalItemCount; }
    public void setTotalItemCount(Integer totalItemCount) { this.totalItemCount = totalItemCount; }

    public BigDecimal getValuation() { return valuation; }
    public void setValuation(BigDecimal valuation) { this.valuation = valuation; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public Boolean getIsDuplicate() { return isDuplicate; }
    public void setIsDuplicate(Boolean duplicate) { isDuplicate = duplicate; }

    public List<PawnItem> getItems() { return items; }
    public void setItems(List<PawnItem> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void addItem(PawnItem item) {
        items.add(item);
        item.setPawnBill(this);
    }
}

