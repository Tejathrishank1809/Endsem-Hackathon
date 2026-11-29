
package com.primehaven.paymentservice;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PropertyClient propertyClient;

    public PaymentService(
            PaymentRepository paymentRepository,
            PropertyClient propertyClient) {
        this.paymentRepository = paymentRepository;
        this.propertyClient = propertyClient;
    }

    @Transactional
    public Payment processPayment(PaymentRequest request) {

        // Validate payment method
        String method = request.getPaymentMethod()
                .trim().toUpperCase(Locale.ROOT);

        if (!method.equals("UPI")
                && !method.equals("CARD")
                && !method.equals("NET_BANKING")) {
            throw new IllegalArgumentException(
                    "Payment method must be UPI, CARD or NET_BANKING");
        }

        // Retrieve actual property details
        PropertyResponse property =
                propertyClient.getProperty(request.getPropertyId());

        if (property == null || property.getPrice() == null) {
            throw new IllegalArgumentException(
                    "Property details or price could not be found");
        }

        // Verify property availability
        if (property.getStatus() == null
                || !property.getStatus().equalsIgnoreCase("AVAILABLE")) {
            throw new IllegalArgumentException(
                    "This property is not available for payment");
        }

        BigDecimal actualAmount = property.getPrice();

        if (actualAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Invalid property price");
        }

        // Validate the requested demo outcome
        String outcome = request.getSimulateOutcome()
                .trim().toUpperCase(Locale.ROOT);

        if (!outcome.equals("SUCCESS")
                && !outcome.equals("FAILED")
                && !outcome.equals("PENDING")) {
            throw new IllegalArgumentException(
                    "Outcome must be SUCCESS, FAILED or PENDING");
        }

        // Create payment record
        Payment payment = new Payment();

        payment.setPropertyId(property.getId());
        payment.setCustomerName(request.getCustomerName().trim());
        payment.setCustomerEmail(
                request.getCustomerEmail().trim().toLowerCase(Locale.ROOT));
        payment.setAmount(actualAmount);
        payment.setPaymentMethod(method);
        payment.setTransactionReference(
                "PH-" + UUID.randomUUID().toString().toUpperCase(Locale.ROOT));
        payment.setStatus(outcome);

        return paymentRepository.save(payment);
    }

    public Payment getPayment(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));
    }

    public java.util.List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public java.util.List<Payment> getPaymentsByEmail(String email) {
        return paymentRepository
                .findByCustomerEmailOrderByCreatedAtDesc(
                        email.trim().toLowerCase(Locale.ROOT));
    }
}
