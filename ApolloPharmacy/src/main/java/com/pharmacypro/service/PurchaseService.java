package com.pharmacypro.service;

import com.pharmacypro.dto.*;
import com.pharmacypro.entity.*;
import com.pharmacypro.exception.BusinessRuleException;
import com.pharmacypro.exception.ResourceNotFoundException;
import com.pharmacypro.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class PurchaseService {
    private final PurchaseRepository purchases;
    private final SupplierRepository suppliers;
    private final MedicineRepository medicines;
    private final MedicineBatchRepository batches;

    public PurchaseService(PurchaseRepository purchases, SupplierRepository suppliers,
                           MedicineRepository medicines, MedicineBatchRepository batches) {
        this.purchases=purchases; this.suppliers=suppliers; this.medicines=medicines; this.batches=batches;
    }

    @Transactional
    public PurchaseResponse create(PurchaseRequest request){
        Supplier supplier=suppliers.findById(request.supplierId())
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: "+request.supplierId()));
        if(!supplier.isActive()) throw new BusinessRuleException("Supplier is inactive");

        Purchase purchase=new Purchase();
        purchase.setSupplier(supplier);
        purchase.setInvoiceNumber("PO-"+LocalDate.now().getYear()+"-"+UUID.randomUUID().toString().substring(0,8).toUpperCase());
        purchase.setStatus(PurchaseStatus.DRAFT);

        BigDecimal subtotal=BigDecimal.ZERO;
        BigDecimal gstAmount=BigDecimal.ZERO;
        for(PurchaseItemRequest line:request.items()){
            Medicine medicine=medicines.findById(line.medicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: "+line.medicineId()));
            if(line.expiryDate().isBefore(LocalDate.now())) throw new BusinessRuleException("Expiry date cannot be in the past for "+medicine.getName());

            BigDecimal lineSubtotal=line.purchasePrice().multiply(BigDecimal.valueOf(line.quantity())).setScale(2,RoundingMode.HALF_UP);
            BigDecimal lineGst=lineSubtotal.multiply(medicine.getGstPercentage()).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);
            BigDecimal lineTotal=lineSubtotal.add(lineGst).setScale(2,RoundingMode.HALF_UP);

            PurchaseItem item=new PurchaseItem();
            item.setMedicine(medicine); item.setBatchNumber(line.batchNumber().trim()); item.setExpiryDate(line.expiryDate());
            item.setQuantity(line.quantity()); item.setPurchasePrice(line.purchasePrice()); item.setGstPercentage(medicine.getGstPercentage());
            item.setSubtotal(lineSubtotal); item.setGstAmount(lineGst); item.setTotalAmount(lineTotal);
            purchase.addItem(item);
            subtotal=subtotal.add(lineSubtotal); gstAmount=gstAmount.add(lineGst);
        }
        subtotal=subtotal.setScale(2,RoundingMode.HALF_UP);
        gstAmount=gstAmount.setScale(2,RoundingMode.HALF_UP);
        purchase.setSubtotal(subtotal); purchase.setGstAmount(gstAmount);
        purchase.setTotalAmount(subtotal.add(gstAmount).setScale(2,RoundingMode.HALF_UP));
        return toResponse(purchases.save(purchase));
    }

    @Transactional(readOnly=true)
    public Page<PurchaseResponse> search(String invoice, Long supplierId, int page, int size){
        Pageable pageable=PageRequest.of(page,size,Sort.by(Sort.Order.desc("purchaseDate"),Sort.Order.desc("id")));
        Page<Purchase> result;
        if(supplierId!=null) result=purchases.findBySupplierId(supplierId,pageable);
        else if(invoice!=null&&!invoice.isBlank()) result=purchases.findByInvoiceNumberContainingIgnoreCase(invoice.trim(),pageable);
        else result=purchases.findAll(pageable);
        return result.map(this::toResponse);
    }

    @Transactional(readOnly=true)
    public PurchaseResponse get(Long id){return toResponse(find(id));}

    @Transactional
    public PurchaseResponse receive(Long id){
        Purchase purchase=find(id);
        if(purchase.getStatus()!=PurchaseStatus.DRAFT) throw new BusinessRuleException("Purchase has already been "+purchase.getStatus()+" and cannot be received again");

        for(PurchaseItem item:purchase.getItems()){
            Medicine medicine=item.getMedicine();
            MedicineBatch batch=batches.findByMedicineIdAndBatchNumber(medicine.getId(),item.getBatchNumber()).orElseGet(() -> {
                MedicineBatch newBatch=new MedicineBatch(); newBatch.setMedicine(medicine); newBatch.setBatchNumber(item.getBatchNumber()); newBatch.setExpiryDate(item.getExpiryDate()); newBatch.setPurchasePrice(item.getPurchasePrice()); newBatch.setQuantity(0); return newBatch;
            });
            batch.setExpiryDate(item.getExpiryDate()); batch.setPurchasePrice(item.getPurchasePrice());
            batch.setQuantity(batch.getQuantity()+item.getQuantity());
            batches.save(batch);

            medicine.setQuantity(medicine.getQuantity()+item.getQuantity());
            medicine.setPurchasePrice(item.getPurchasePrice());
            medicines.save(medicine);
        }
        purchase.setStatus(PurchaseStatus.RECEIVED);
        return toResponse(purchases.save(purchase));
    }

    @Transactional
    public PurchaseResponse cancel(Long id){
        Purchase purchase=find(id);
        if(purchase.getStatus()==PurchaseStatus.RECEIVED) throw new BusinessRuleException("Received purchase cannot be cancelled");
        if(purchase.getStatus()==PurchaseStatus.CANCELLED) throw new BusinessRuleException("Purchase is already cancelled");
        purchase.setStatus(PurchaseStatus.CANCELLED); return toResponse(purchases.save(purchase));
    }

    private Purchase find(Long id){return purchases.findById(id).orElseThrow(() -> new ResourceNotFoundException("Purchase not found: "+id));}

    private PurchaseResponse toResponse(Purchase p){
        Supplier s=p.getSupplier();
        SupplierResponse supplier=new SupplierResponse(s.getId(),s.getName(),s.getContactPerson(),s.getPhone(),s.getEmail(),s.getAddress(),s.getGstin(),s.isActive());
        java.util.List<PurchaseItemResponse> items=p.getItems().stream().map(i -> new PurchaseItemResponse(i.getId(),i.getMedicine().getId(),i.getMedicine().getName(),i.getBatchNumber(),i.getExpiryDate(),i.getQuantity(),i.getPurchasePrice(),i.getGstPercentage(),i.getSubtotal(),i.getGstAmount(),i.getTotalAmount())).toList();
        return new PurchaseResponse(p.getId(),p.getInvoiceNumber(),supplier,p.getStatus(),p.getPurchaseDate(),p.getSubtotal(),p.getGstAmount(),p.getTotalAmount(),items);
    }
}
