package com.saj.billing.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;

@Entity
@Table(name = "pawn_sequences")
public class PawnSequence {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "current_prefix", nullable = false, length = 10)
    private String currentPrefix;

    @Min(0)
    @Max(999999)
    @Column(name = "last_number", nullable = false)
    private Integer lastNumber;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public PawnSequence() {}

    public PawnSequence(Integer id, String currentPrefix, Integer lastNumber, LocalDateTime updatedAt) {
        this.id = id;
        this.currentPrefix = currentPrefix;
        this.lastNumber = lastNumber;
        this.updatedAt = updatedAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCurrentPrefix() {
        return currentPrefix;
    }

    public void setCurrentPrefix(String currentPrefix) {
        this.currentPrefix = currentPrefix;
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

