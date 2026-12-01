package com.pharmacypro.controller;

import com.pharmacypro.dto.*;
import com.pharmacypro.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    private final PurchaseService service;
    public PurchaseController(PurchaseService service){this.service=service;}

    @PostMapping public ResponseEntity<PurchaseResponse> create(@Valid @RequestBody PurchaseRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
    @GetMapping public Page<PurchaseResponse> search(@RequestParam(required=false) String invoice,@RequestParam(required=false) Long supplierId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.search(invoice,supplierId,page,size);}
    @GetMapping("/{id}") public PurchaseResponse get(@PathVariable Long id){return service.get(id);}
    @PutMapping("/{id}/receive") public PurchaseResponse receive(@PathVariable Long id){return service.receive(id);}
    @PutMapping("/{id}/cancel") public PurchaseResponse cancel(@PathVariable Long id){return service.cancel(id);}
}
