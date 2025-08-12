package com.iprody.crm.payment_service.repository;

import com.iprody.crm.payment_service.model.entity.Payment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@Sql(scripts = "classpath:sql/test-data.sql")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PaymentRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private PaymentRepository paymentRepository;


    @Test
    void save_ShouldSavePaymentWithAllFields() {
        Payment payment = Payment.builder()
                .inquiryRefId(UUID.randomUUID())
                .amount(new BigDecimal("100.50"))
                .currency("USD")
                .transactionRefId(UUID.randomUUID())
                .status(Payment.Status.PENDING)
                .note("Test payment")
                .updatedAt(Instant.now())
                .createdAt(Instant.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        assertNotNull(savedPayment.getGuid());
        assertEquals(payment.getInquiryRefId(), savedPayment.getInquiryRefId());
        assertEquals(payment.getAmount(), savedPayment.getAmount());
        assertEquals(payment.getCurrency(), savedPayment.getCurrency());
        assertEquals(payment.getTransactionRefId(), savedPayment.getTransactionRefId());
        assertEquals(payment.getStatus(), savedPayment.getStatus());
        assertEquals(payment.getNote(), savedPayment.getNote());
        assertNotNull(savedPayment.getCreatedAt());
        assertNotNull(savedPayment.getUpdatedAt());
    }

    @Test
    void findById_WhenPaymentExists_ShouldReturnPayment() {
        UUID guid = UUID.fromString("00000000-0000-0000-0000-000000000001");

        Optional<Payment> foundPayment = paymentRepository.findById(guid);

        assertTrue(foundPayment.isPresent());
        assertEquals(guid, foundPayment.get().getGuid());
    }

    @Test
    void findById_WhenPaymentNotExists_ShouldReturnEmpty() {
        UUID guid = UUID.randomUUID();

        Optional<Payment> foundPayment = paymentRepository.findById(guid);

        assertTrue(foundPayment.isEmpty());
    }

    @Test
    void findAll_WithPagination_ShouldReturnPage() {
        PageRequest pageable = PageRequest.of(0, 2, Sort.by("createdAt").descending());

        Page<Payment> paymentPage = paymentRepository.findAll(pageable);

        assertEquals(2, paymentPage.getContent().size());
        assertTrue(paymentPage.getTotalElements() >= 3);
    }
}
