package com.pharmacypro.service;

import com.pharmacypro.dto.SupplierRequest;
import com.pharmacypro.dto.SupplierResponse;
import com.pharmacypro.entity.Supplier;
import com.pharmacypro.exception.BusinessRuleException;
import com.pharmacypro.exception.ResourceNotFoundException;
import com.pharmacypro.repository.PurchaseRepository;
import com.pharmacypro.repository.SupplierRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {
    private final SupplierRepository suppliers;
    private final PurchaseRepository purchases;

    public SupplierService(SupplierRepository suppliers, PurchaseRepository purchases) {
        this.suppliers=suppliers;
        this.purchases=purchases;
    }

    @Transactional public SupplierResponse create(SupplierRequest request) {
        Supplier s=new Supplier(); copy(request,s); s.setActive(request.active());
        return toResponse(suppliers.save(s));
    }

    @Transactional(readOnly=true)
    public Page<SupplierResponse> search(String name, int page, int size) {
        Pageable pageable=PageRequest.of(page,size,Sort.by("name"));
        Page<Supplier> result=(name==null||name.isBlank())?suppliers.findAll(pageable):suppliers.findByNameContainingIgnoreCase(name.trim(),pageable);
        return result.map(this::toResponse);
    }

    @Transactional(readOnly=true) public SupplierResponse get(Long id){return toResponse(find(id));}

    @Transactional public SupplierResponse update(Long id, SupplierRequest request){
        Supplier s=find(id); copy(request,s); s.setActive(request.active()); return toResponse(suppliers.save(s));
    }

    @Transactional public void delete(Long id){
        Supplier s=find(id);
        if(purchases.existsBySupplierId(id)) throw new BusinessRuleException("Supplier cannot be deleted because purchase history exists");
        suppliers.delete(s);
    }

    private Supplier find(Long id){return suppliers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier not found: "+id));}
    private void copy(SupplierRequest r,Supplier s){
        s.setName(r.name()); s.setContactPerson(r.contactPerson()); s.setPhone(r.phone()); s.setEmail(r.email()); s.setAddress(r.address()); s.setGstin(r.gstin());
    }
    private SupplierResponse toResponse(Supplier s){return new SupplierResponse(s.getId(),s.getName(),s.getContactPerson(),s.getPhone(),s.getEmail(),s.getAddress(),s.getGstin(),s.isActive());}
}
