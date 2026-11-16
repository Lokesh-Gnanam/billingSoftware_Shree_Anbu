package com.saj.billing.repository;

import com.saj.billing.model.PawnSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PawnSequenceRepository extends JpaRepository<PawnSequence, Integer> {
    Optional<PawnSequence> findById(Integer id);
}

