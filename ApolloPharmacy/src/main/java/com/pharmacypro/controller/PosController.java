package com.pharmacypro.controller;

import com.pharmacypro.dto.*;
import com.pharmacypro.service.SaleService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pos")
public class PosController {
    private final SaleService service;
    public PosController(SaleService service){this.service=service;}

    @GetMapping("/medicines")
    public Page<PosMedicineResponse> search(@RequestParam(defaultValue="") String search,
                                            @RequestParam(defaultValue="0") int page,
                                            @RequestParam(defaultValue="50") int size){return service.searchPos(search,page,size);}

    @GetMapping("/medicines/{id}/batches")
    public List<PosMedicineBatchResponse> batches(@PathVariable Long id){return service.batches(id);}
}
