package com.pharmacypro.service;

import com.pharmacypro.entity.*;
import com.pharmacypro.exception.BusinessRuleException;
import com.pharmacypro.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {
    @Mock PurchaseRepository purchaseRepository;
    @Mock SupplierRepository supplierRepository;
    @Mock MedicineRepository medicineRepository;
    @Mock MedicineBatchRepository batchRepository;
    @InjectMocks PurchaseService service;

    @Test void receivingPurchaseUpdatesStockExactlyOnce() {
        Medicine medicine=new Medicine(); medicine.setId(1L); medicine.setName("Paracetamol"); medicine.setQuantity(10); medicine.setPurchasePrice(new BigDecimal("2.00")); medicine.setGstPercentage(new BigDecimal("5"));
        Supplier supplier=new Supplier(); supplier.setId(1L); supplier.setName("Test Supplier"); supplier.setActive(true);
        Purchase purchase=new Purchase(); purchase.setId(1L); purchase.setInvoiceNumber("PO-TEST-1"); purchase.setSupplier(supplier); purchase.setStatus(PurchaseStatus.DRAFT);
        PurchaseItem item=new PurchaseItem(); item.setMedicine(medicine); item.setBatchNumber("BATCH-1"); item.setExpiryDate(LocalDate.now().plusYears(1)); item.setQuantity(25); item.setPurchasePrice(new BigDecimal("2.00")); item.setGstPercentage(new BigDecimal("5")); purchase.addItem(item);
        MedicineBatch batch=new MedicineBatch(); batch.setMedicine(medicine); batch.setBatchNumber("BATCH-1"); batch.setExpiryDate(LocalDate.now().plusYears(1)); batch.setPurchasePrice(new BigDecimal("2.00")); batch.setQuantity(5);

        when(purchaseRepository.findById(1L)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(purchase)).thenReturn(purchase);
        when(batchRepository.findByMedicineIdAndBatchNumber(1L,"BATCH-1")).thenReturn(Optional.of(batch));

        service.receive(1L);

        Assertions.assertEquals(35, medicine.getQuantity());
        Assertions.assertEquals(30, batch.getQuantity());
        Assertions.assertEquals(PurchaseStatus.RECEIVED, purchase.getStatus());
        verify(medicineRepository,times(1)).save(medicine);
        verify(batchRepository,times(1)).save(batch);

        Assertions.assertThrows(BusinessRuleException.class, () -> service.receive(1L));
        verify(medicineRepository,times(1)).save(medicine);
        verify(batchRepository,times(1)).save(batch);
    }
}