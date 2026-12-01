package com.pharmacypro.controller;

import com.pharmacypro.dto.SupplierRequest;
import com.pharmacypro.dto.SupplierResponse;
import com.pharmacypro.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {
    private final SupplierService service;
    public SupplierController(SupplierService service){this.service=service;}

    @PostMapping public ResponseEntity<SupplierResponse> create(@Valid @RequestBody SupplierRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
    @GetMapping public Page<SupplierResponse> search(@RequestParam(required=false) String name,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.search(name,page,size);}
    @GetMapping("/{id}") public SupplierResponse get(@PathVariable Long id){return service.get(id);}
    @PutMapping("/{id}") public SupplierResponse update(@PathVariable Long id,@Valid @RequestBody SupplierRequest request){return service.update(id,request);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
