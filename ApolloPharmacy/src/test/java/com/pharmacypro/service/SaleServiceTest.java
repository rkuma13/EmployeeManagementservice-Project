 package com.pharmacypro.service;

import com.pharmacypro.dto.*;
import com.pharmacypro.entity.*;
import com.pharmacypro.exception.BusinessRuleException;
import com.pharmacypro.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {
    @Mock SaleRepository saleRepository;
    @Mock MedicineRepository medicineRepository;
    @Mock MedicineBatchRepository batchRepository;
    @InjectMocks SaleService service;

    private Medicine medicine(){Medicine m=new Medicine();m.setId(1L);m.setName("Paracetamol");m.setBarcode("123");m.setSellingPrice(new BigDecimal("10.00"));m.setGstPercentage(new BigDecimal("12"));m.setQuantity(20);return m;}
    private MedicineBatch batch(Medicine m,int qty,LocalDate expiry){MedicineBatch b=new MedicineBatch();b.setId(10L);b.setMedicine(m);b.setBatchNumber("B1");b.setQuantity(qty);b.setExpiryDate(expiry);b.setPurchasePrice(new BigDecimal("5.00"));return b;}

    @Test void successfulSaleDeductsBatchAndMedicine(){Medicine m=medicine();MedicineBatch b=batch(m,10,LocalDate.now().plusDays(100));when(saleRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());when(medicineRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(m));when(batchRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(b));when(saleRepository.save(any(Sale.class))).thenAnswer(i->i.getArgument(0));SaleRequest r=new SaleRequest(null,PaymentMethod.CASH,BigDecimal.ZERO,List.of(new SaleItemRequest(1L,10L,2,BigDecimal.ZERO)),"sale-1");SaleResponse response=service.create(r,null);Assertions.assertEquals(8,b.getQuantity());Assertions.assertEquals(18,m.getQuantity());Assertions.assertEquals(0,new BigDecimal("22.40").compareTo(response.totalAmount()));verify(saleRepository).save(any(Sale.class));}

    @Test void insufficientStockIsRejectedAndNoSaveOccurs(){Medicine m=medicine();MedicineBatch b=batch(m,1,LocalDate.now().plusDays(100));when(saleRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());when(medicineRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(m));when(batchRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(b));SaleRequest r=new SaleRequest(null,PaymentMethod.CASH,BigDecimal.ZERO,List.of(new SaleItemRequest(1L,10L,5,BigDecimal.ZERO)),"sale-2");Assertions.assertThrows(BusinessRuleException.class,()->service.create(r,null));verify(saleRepository,never()).save(any(Sale.class));}

    @Test void expiredBatchIsRejected(){Medicine m=medicine();MedicineBatch b=batch(m,10,LocalDate.now());when(saleRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());when(medicineRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(m));when(batchRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(b));SaleRequest r=new SaleRequest(null,PaymentMethod.CASH,BigDecimal.ZERO,List.of(new SaleItemRequest(1L,10L,1,BigDecimal.ZERO)),"sale-3");Assertions.assertThrows(BusinessRuleException.class,()->service.create(r,null));verify(saleRepository,never()).save(any(Sale.class));}

    @Test void duplicateIdempotencyKeyReturnsExistingSale(){Sale existing=new Sale();existing.setId(99L);existing.setInvoiceNumber("INV-TEST");existing.setPaymentMethod(PaymentMethod.CASH);when(saleRepository.findByIdempotencyKey("dup-key")).thenReturn(Optional.of(existing));SaleRequest r=new SaleRequest(null,PaymentMethod.CASH,BigDecimal.ZERO,List.of(new SaleItemRequest(1L,10L,1,BigDecimal.ZERO)),"dup-key");SaleResponse response=service.create(r,null);Assertions.assertEquals(99L,response.id());verifyNoInteractions(medicineRepository,batchRepository);}

    @Test void cancellationRestoresStockAndIsBlockedTwice(){Medicine m=medicine();MedicineBatch b=batch(m,8,LocalDate.now().plusDays(100));Sale sale=new Sale();sale.setId(1L);sale.setInvoiceNumber("INV-1");sale.setSaleStatus(SaleStatus.COMPLETED);sale.setPaymentMethod(PaymentMethod.CASH);SaleItem item=new SaleItem();item.setMedicineId(1L);item.setMedicineBatchId(10L);item.setMedicineName("Paracetamol");item.setBatchNumber("B1");item.setQuantity(2);item.setUnitPrice(new BigDecimal("10"));item.setGstPercentage(new BigDecimal("12"));item.setGstAmount(new BigDecimal("2.40"));item.setLineTotal(new BigDecimal("24.40"));sale.addItem(item);when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));when(batchRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(b));when(medicineRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(m));when(saleRepository.save(sale)).thenReturn(sale);SaleResponse canceled=service.cancel(1L,"Customer return");Assertions.assertEquals(SaleStatus.CANCELLED,canceled.saleStatus());Assertions.assertEquals(10,b.getQuantity());Assertions.assertEquals(22,m.getQuantity());Assertions.assertThrows(BusinessRuleException.class,()->service.cancel(1L,"again"));}
}