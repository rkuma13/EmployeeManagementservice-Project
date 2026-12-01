package com.pharmacypro.controller;

import com.pharmacypro.dto.*;
import com.pharmacypro.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/sales")
public class SaleController {
    private final SaleService service;
    public SaleController(SaleService service){this.service=service;}

    @PostMapping
    public ResponseEntity<SaleResponse> create(@Valid @RequestBody SaleRequest request,
                                               @RequestHeader(value="Idempotency-Key",required=false) String idempotencyKey){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request,idempotencyKey));
    }

    @GetMapping
    public Page<SaleResponse> search(@RequestParam(required=false) String invoice,
                                     @RequestParam(required=false) LocalDate dateFrom,
                                     @RequestParam(required=false) LocalDate dateTo,
                                     @RequestParam(defaultValue="0") int page,
                                     @RequestParam(defaultValue="10") int size){return service.search(invoice,dateFrom,dateTo,page,size);}

    @GetMapping("/{id}") public SaleResponse get(@PathVariable Long id){return service.get(id);}

    @GetMapping("/invoice/{invoiceNumber}") public SaleResponse byInvoice(@PathVariable String invoiceNumber){return service.byInvoice(invoiceNumber);}

    @PostMapping("/{id}/cancel")
    public SaleResponse cancel(@PathVariable Long id,@RequestBody(required=false) CancelSaleRequest request){
        return service.cancel(id,request==null?null:request.reason());
    }

    @GetMapping("/reports/daily")
    public DailySalesResponse daily(@RequestParam(required=false) LocalDate date){return service.dailyReport(date);}

    @GetMapping("/reports/monthly")
    public MonthlySalesResponse monthly(@RequestParam(defaultValue="0") int year,@RequestParam(defaultValue="0") int month){return service.monthlyReport(year,month);}
}