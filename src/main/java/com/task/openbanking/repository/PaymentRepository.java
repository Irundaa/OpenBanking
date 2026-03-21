package com.task.openbanking.repository;

import com.task.openbanking.entity.Payment;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link Payment} entities in the database.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
}
