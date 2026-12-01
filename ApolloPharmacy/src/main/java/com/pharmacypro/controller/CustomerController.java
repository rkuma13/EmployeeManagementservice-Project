package com.pharmacypro.controller;

import com.pharmacypro.dto.*;
import com.pharmacypro.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService service;
    public CustomerController(CustomerService service){this.service=service;}

    @PostMapping public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
    @GetMapping public Page<CustomerResponse> search(@RequestParam(required=false) String name,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.search(name,page,size);}
    @GetMapping("/{id}") public CustomerResponse get(@PathVariable Long id){return service.get(id);}
    @PutMapping("/{id}") public CustomerResponse update(@PathVariable Long id,@Valid @RequestBody CustomerRequest request){return service.update(id,request);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
