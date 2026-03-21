package com.task.openbanking.repository;

import java.util.UUID;
import com.task.openbanking.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link Payment} entities in the database.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
}
