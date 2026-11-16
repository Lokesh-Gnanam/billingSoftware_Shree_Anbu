package com.saj.billing.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bill_daily_sequences")
public class BillDailySequence {

    @Id
    @Column(name = "bill_date", nullable = false)
    private LocalDate billDate;

    @Min(0)
    @Max(99)
    @Column(name = "last_number", nullable = false)
    private Integer lastNumber;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BillDailySequence() {}

    public BillDailySequence(LocalDate billDate, Integer lastNumber, LocalDateTime updatedAt) {
        this.billDate = billDate;
        this.lastNumber = lastNumber;
        this.updatedAt = updatedAt;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    public Integer getLastNumber() {
        return lastNumber;
    }

    public void setLastNumber(Integer lastNumber) {
        this.lastNumber = lastNumber;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

