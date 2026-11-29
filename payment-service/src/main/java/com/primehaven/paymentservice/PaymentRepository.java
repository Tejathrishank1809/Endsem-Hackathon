
package com.primehaven.paymentservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);

    List<Payment> findByPropertyIdOrderByCreatedAtDesc(Long propertyId);

    Optional<Payment> findByTransactionReference(String transactionReference);
}
