package com.pharmacypro.repository;

import com.pharmacypro.entity.Sale;
import com.pharmacypro.entity.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    Optional<Sale> findByIdempotencyKey(String idempotencyKey);
    Optional<Sale> findByInvoiceNumber(String invoiceNumber);
    Page<Sale> findByInvoiceNumberContainingIgnoreCase(String invoiceNumber, Pageable pageable);
    List<Sale> findBySaleDateBetweenAndSaleStatus(LocalDateTime startDate, LocalDateTime endDate, SaleStatus saleStatus);
    List<Sale> findBySaleDateBetween(LocalDateTime startDate, LocalDateTime endDate);
}