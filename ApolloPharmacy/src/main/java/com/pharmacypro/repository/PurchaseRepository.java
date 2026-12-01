package com.pharmacypro.repository;

import com.pharmacypro.entity.Purchase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    Page<Purchase> findByInvoiceNumberContainingIgnoreCase(String invoiceNumber, Pageable pageable);
    Page<Purchase> findBySupplierId(Long supplierId, Pageable pageable);
    boolean existsBySupplierId(Long supplierId);
}