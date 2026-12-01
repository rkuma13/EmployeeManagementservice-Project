package com.pharmacypro.service;

import com.pharmacypro.dto.*;
import com.pharmacypro.entity.Customer;
import com.pharmacypro.exception.ResourceNotFoundException;
import com.pharmacypro.repository.CustomerRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    public CustomerService(CustomerRepository customers){this.customers=customers;}

    @Transactional public CustomerResponse create(CustomerRequest request){Customer c=new Customer();copy(c,request);return toResponse(customers.save(c));}
    @Transactional(readOnly=true) public Page<CustomerResponse> search(String name,int page,int size){Pageable p=PageRequest.of(page,size,Sort.by("name"));Page<Customer> r=(name==null||name.isBlank())?customers.findAll(p):customers.findByNameContainingIgnoreCase(name.trim(),p);return r.map(this::toResponse);}
    @Transactional(readOnly=true) public CustomerResponse get(Long id){return toResponse(find(id));}
    @Transactional public CustomerResponse update(Long id,CustomerRequest request){Customer c=find(id);copy(c,request);return toResponse(customers.save(c));}
    @Transactional public void delete(Long id){customers.delete(find(id));}
    private Customer find(Long id){return customers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found: "+id));}
    private void copy(Customer c,CustomerRequest r){c.setName(r.name());c.setPhone(r.phone());c.setEmail(r.email());c.setAddress(r.address());}
    private CustomerResponse toResponse(Customer c){return new CustomerResponse(c.getId(),c.getName(),c.getPhone(),c.getEmail(),c.getAddress());}
}
