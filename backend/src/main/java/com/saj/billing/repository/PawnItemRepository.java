package com.saj.billing.repository;

import com.saj.billing.model.PawnItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PawnItemRepository extends JpaRepository<PawnItem, String> {
    List<PawnItem> findByPawnBillId(String billId);
}

