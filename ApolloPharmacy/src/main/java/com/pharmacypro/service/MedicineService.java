package com.pharmacypro.service;

import com.pharmacypro.dto.*;
import com.pharmacypro.entity.Medicine;
import com.pharmacypro.exception.ResourceNotFoundException;
import com.pharmacypro.repository.MedicineRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicineService {
    private final MedicineRepository repository;
    public MedicineService(MedicineRepository repository) { this.repository = repository; }

    @Transactional
    public MedicineResponse create(MedicineRequest r) { return toResponse(repository.save(newMedicine(r))); }
    @Transactional(readOnly=true)
    public Page<MedicineResponse> list(String name, String barcode, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Medicine> result;
        if (barcode != null && !barcode.isBlank()) {
            java.util.Optional<Medicine> found = repository.findByBarcode(barcode);
            result = found.map(m -> new PageImpl<>(java.util.List.of(m), pageable, 1))
                .orElseGet(() -> new PageImpl<>(java.util.List.of(), pageable, 0));
        } else if (name != null && !name.isBlank()) {
            result = repository.findByNameContainingIgnoreCase(name, pageable);
        } else result = repository.findAll(pageable);
        return result.map(this::toResponse);
    }
    @Transactional(readOnly=true)
    public MedicineResponse get(Long id) { return toResponse(find(id)); }
    @Transactional
    public MedicineResponse update(Long id, MedicineRequest r) { Medicine m=find(id); copy(r,m); return toResponse(repository.save(m)); }
    @Transactional
    public void delete(Long id) { repository.delete(find(id)); }

    private Medicine find(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Medicine not found: "+id)); }
    private Medicine newMedicine(MedicineRequest r) { Medicine m=new Medicine(); copy(r,m); return m; }
    private void copy(MedicineRequest r, Medicine m) {
        m.setName(r.name()); m.setBarcode(r.barcode()); m.setCategory(r.category()); m.setBatchNumber(r.batchNumber());
        m.setExpiryDate(r.expiryDate()); m.setPurchasePrice(r.purchasePrice()); m.setSellingPrice(r.sellingPrice());
        m.setGstPercentage(r.gstPercentage()); m.setQuantity(r.quantity()); m.setMinimumStockLevel(r.minimumStockLevel());
    }
    private MedicineResponse toResponse(Medicine m) { return new MedicineResponse(m.getId(),m.getName(),m.getBarcode(),m.getCategory(),m.getBatchNumber(),m.getExpiryDate(),m.getPurchasePrice(),m.getSellingPrice(),m.getGstPercentage(),m.getQuantity(),m.getMinimumStockLevel()); }
}