package com.saj.billing.repository;

import com.saj.billing.model.BillDailySequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface BillDailySequenceRepository extends JpaRepository<BillDailySequence, LocalDate> {
    Optional<BillDailySequence> findByBillDate(LocalDate billDate);
}

