package com.pharmacypro.controller;

import com.pharmacypro.dto.*;
import com.pharmacypro.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
    private final MedicineService service;
    public MedicineController(MedicineService service) { this.service = service; }

    @PostMapping public ResponseEntity<MedicineResponse> create(@Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @GetMapping public Page<MedicineResponse> list(@RequestParam(required=false) String name,
            @RequestParam(required=false) String barcode, @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="10") int size) { return service.list(name,barcode,page,size); }
    @GetMapping("/{id}") public MedicineResponse get(@PathVariable Long id) { return service.get(id); }
    @PutMapping("/{id}") public MedicineResponse update(@PathVariable Long id, @Valid @RequestBody MedicineRequest request) { return service.update(id,request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}