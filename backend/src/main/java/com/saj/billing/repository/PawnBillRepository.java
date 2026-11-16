package com.saj.billing.repository;

import com.saj.billing.model.PawnBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PawnBillRepository extends JpaRepository<PawnBill, String> {
    Optional<PawnBill> findByBillId(String billId);
    Optional<PawnBill> findByPawnNumber(String pawnNumber);
    boolean existsByBillId(String billId);
    boolean existsByPawnNumber(String pawnNumber);
    List<PawnBill> findByPawnDate(LocalDate pawnDate);
    List<PawnBill> findByPawnDateBetween(LocalDate startDate, LocalDate endDate);
    List<PawnBill> findTop50ByOrderByCreatedAtDesc();
}

