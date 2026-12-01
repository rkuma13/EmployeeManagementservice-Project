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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SaleService {
    private final SaleRepository sales;
    private final MedicineRepository medicines;
    private final MedicineBatchRepository batches;

    public SaleService(SaleRepository sales, MedicineRepository medicines, MedicineBatchRepository batches){
        this.sales=sales; this.medicines=medicines; this.batches=batches;
    }

    @Transactional(readOnly=true)
    public Page<PosMedicineResponse> searchPos(String search,int page,int size){
        Pageable pageable=PageRequest.of(page,size,Sort.by("name"));
        Page<Medicine> result;
        if(search==null||search.isBlank()) result=medicines.findAll(pageable);
        else if(search.trim().matches("\\d+")){
            java.util.Optional<Medicine> found=medicines.findByBarcode(search.trim());
            if(found.isPresent()) result=new PageImpl<>(List.of(found.get()),pageable,1); else result=Page.empty(pageable);
        }else result=medicines.findByNameContainingIgnoreCase(search.trim(),pageable);
        return result.map(m->{int available=batches.findAvailableFefo(m.getId(),LocalDate.now()).stream().mapToInt(MedicineBatch::getQuantity).sum();
            return new PosMedicineResponse(m.getId(),m.getName(),m.getBarcode(),m.getCategory(),m.getSellingPrice(),m.getGstPercentage(),available);});
    }

    @Transactional(readOnly=true)
    public List<PosMedicineBatchResponse> batches(Long medicineId){
        if(medicines.findById(medicineId).isEmpty()) throw new ResourceNotFoundException("Medicine not found: "+medicineId);
        return batches.findAvailableFefo(medicineId,LocalDate.now()).stream()
            .map(b->new PosMedicineBatchResponse(b.getId(),b.getBatchNumber(),b.getExpiryDate(),b.getQuantity())).toList();
    }

    @Transactional
    public SaleResponse create(SaleRequest request,String headerKey){
        if(request.items()==null||request.items().isEmpty()) throw new BusinessRuleException("Sale must contain at least one item");
        if(request.paymentMethod()==null) throw new BusinessRuleException("Payment method is required");
        if(request.discountAmount()==null||request.discountAmount().compareTo(BigDecimal.ZERO)<0) throw new BusinessRuleException("Invalid discount amount");

        String key=(headerKey!=null&&!headerKey.isBlank())?headerKey.trim():request.idempotencyKey();
        if(key==null||key.isBlank()) key=makeRequestHash(request);
        Optional<Sale> existing=sales.findByIdempotencyKey(key);
        if(existing.isPresent()) return toResponse(existing.get());

        Sale sale=new Sale(); sale.setIdempotencyKey(key); sale.setCustomerId(request.customerId()); sale.setPaymentMethod(request.paymentMethod()); sale.setPaymentStatus(PaymentStatus.PAID); sale.setSaleStatus(SaleStatus.COMPLETED);
        sale.setInvoiceNumber(generateInvoiceNumber());

        BigDecimal gross=BigDecimal.ZERO;
        BigDecimal lineDiscountTotal=BigDecimal.ZERO;
        BigDecimal gstTotal=BigDecimal.ZERO;

        for(SaleItemRequest line:request.items()){
            Medicine medicine=medicines.findByIdForUpdate(line.medicineId()).orElseThrow(() -> new ResourceNotFoundException("Medicine not found: "+line.medicineId()));
            if(line.quantity()==null||line.quantity()<1) throw new BusinessRuleException("Invalid quantity for "+medicine.getName());
            BigDecimal lineDiscount=line.discount()==null?BigDecimal.ZERO:line.discount();

            List<MedicineBatch> available;
            if(line.medicineBatchId()!=null){
                MedicineBatch selected=batches.findByIdForUpdate(line.medicineBatchId()).orElseThrow(() -> new ResourceNotFoundException("Medicine batch not found: "+line.medicineBatchId()));
                if(!Objects.equals(selected.getMedicine().getId(),medicine.getId())) throw new BusinessRuleException("Selected batch does not belong to the medicine");
                if(selected.getExpiryDate().isBefore(LocalDate.now())||selected.getExpiryDate().isEqual(LocalDate.now())) throw new BusinessRuleException("Cannot sell expired batch "+selected.getBatchNumber());
                available=new ArrayList<>(); available.add(selected);
            }else available=batches.findAvailableFefoForUpdate(medicine.getId(),LocalDate.now());

            int remaining=line.quantity();
            if(available.stream().mapToInt(MedicineBatch::getQuantity).sum()<remaining) throw new BusinessRuleException("Insufficient stock for "+medicine.getName());

            int lineQuantityAllocated=0;
            BigDecimal medicineUnit=medicine.getSellingPrice();
            BigDecimal grossLine=medicineUnit.multiply(BigDecimal.valueOf(line.quantity())).setScale(2,RoundingMode.HALF_UP);
            if(lineDiscount.compareTo(grossLine)>0) throw new BusinessRuleException("Line discount cannot exceed subtotal for "+medicine.getName());
            BigDecimal taxableLine=grossLine.subtract(lineDiscount).setScale(2,RoundingMode.HALF_UP);
            BigDecimal gstLine=taxableLine.multiply(medicine.getGstPercentage()).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);

            for(MedicineBatch batch:available){
                if(remaining<=0) break;
                int take=Math.min(remaining,batch.getQuantity());
                batch.setQuantity(batch.getQuantity()-take); batches.save(batch);
                remaining-=take; lineQuantityAllocated+=take;

                SaleItem item=new SaleItem(); item.setMedicineId(medicine.getId()); item.setMedicineBatchId(batch.getId()); item.setMedicineNameSnapshot(medicine.getName()); item.setBatchNumberSnapshot(batch.getBatchNumber()); item.setQuantity(take); item.setUnitPrice(medicineUnit); item.setGstPercentage(medicine.getGstPercentage());
                BigDecimal batchGross=grossLine.multiply(BigDecimal.valueOf(take)).divide(BigDecimal.valueOf(line.quantity()),6,RoundingMode.HALF_UP).setScale(2,RoundingMode.HALF_UP);
                BigDecimal batchDiscount=lineDiscount.multiply(BigDecimal.valueOf(take)).divide(BigDecimal.valueOf(line.quantity()),6,RoundingMode.HALF_UP).setScale(2,RoundingMode.HALF_UP);
                BigDecimal batchGst=gstLine.multiply(BigDecimal.valueOf(take)).divide(BigDecimal.valueOf(line.quantity()),6,RoundingMode.HALF_UP).setScale(2,RoundingMode.HALF_UP);
                item.setDiscount(batchDiscount); item.setGstAmount(batchGst);
                item.setLineTotal(batchGross.subtract(batchDiscount).add(batchGst).setScale(2,RoundingMode.HALF_UP));

                sale.addItem(item);
            }
            if(remaining>0) throw new BusinessRuleException("Insufficient stock for "+medicine.getName());

            medicine.setQuantity(medicine.getQuantity()-line.quantity());
            if(medicine.getQuantity()<0) throw new BusinessRuleException("Negative inventory prevented for "+medicine.getName());
            medicines.save(medicine);

            gross=gross.add(grossLine); lineDiscountTotal=lineDiscountTotal.add(lineDiscount); gstTotal=gstTotal.add(gstLine);
        }

        BigDecimal netGross=gross.subtract(lineDiscountTotal).setScale(2,RoundingMode.HALF_UP);
        if(request.discountAmount().compareTo(netGross)>0) throw new BusinessRuleException("Sale discount cannot exceed payable subtotal");
        BigDecimal totalBeforeSaleDiscount=netGross.add(gstTotal).setScale(2,RoundingMode.HALF_UP);
        if(totalBeforeSaleDiscount.compareTo(BigDecimal.ZERO)<0) throw new BusinessRuleException("Invalid sale total");
        BigDecimal total=netGross.subtract(request.discountAmount()).add(gstTotal).setScale(2,RoundingMode.HALF_UP);
        sale.setSubtotal(gross); sale.setDiscountAmount(request.discountAmount()); sale.setGstAmount(gstTotal); sale.setTotalAmount(total);

        // Apply the whole-invoice discount proportionally to taxable sale items.
        if(request.discountAmount().compareTo(BigDecimal.ZERO)>0){
            BigDecimal remaining=request.discountAmount().setScale(2,RoundingMode.HALF_UP);
            gstTotal=BigDecimal.ZERO;
            List<SaleItem> saleItems=sale.getItems();
            for(int i=0;i<saleItems.size();i++){
                SaleItem item=saleItems.get(i);
                BigDecimal grossItem=item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2,RoundingMode.HALF_UP);
                BigDecimal existingItemDiscount=item.getDiscount()==null?BigDecimal.ZERO:item.getDiscount();
                BigDecimal netItem=grossItem.subtract(existingItemDiscount).setScale(2,RoundingMode.HALF_UP);
                BigDecimal allocation;
                if(i==saleItems.size()-1) allocation=remaining;
                else{
                    allocation=request.discountAmount().multiply(netItem).divide(netGross,2,RoundingMode.HALF_UP);
                    if(allocation.compareTo(remaining)>0) allocation=remaining;
                }
                remaining=remaining.subtract(allocation).setScale(2,RoundingMode.HALF_UP);
                BigDecimal taxable=netItem.subtract(allocation).setScale(2,RoundingMode.HALF_UP);
                if(taxable.compareTo(BigDecimal.ZERO)<0) taxable=BigDecimal.ZERO;
                BigDecimal itemGst=taxable.multiply(item.getGstPercentage()).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);
                item.setDiscount(existingItemDiscount.add(allocation).setScale(2,RoundingMode.HALF_UP));
                item.setGstAmount(itemGst);
                item.setLineTotal(taxable.add(itemGst).setScale(2,RoundingMode.HALF_UP));
                gstTotal=gstTotal.add(itemGst);
            }
        }

        total=netGross.subtract(request.discountAmount()).add(gstTotal).setScale(2,RoundingMode.HALF_UP);
        sale.setSubtotal(gross); sale.setDiscountAmount(request.discountAmount()); sale.setGstAmount(gstTotal); sale.setTotalAmount(total);
        return toResponse(sales.save(sale));
    }

    private int lineQuantityAllocated(BigDecimal gross,int quantity,int allocated){return allocated;}

    @Transactional(readOnly=true)
    public Page<SaleResponse> search(String invoice,int page,int size){
        Pageable pageable=PageRequest.of(page,size,Sort.by(Sort.Order.desc("saleDate"),Sort.Order.desc("id")));
        Page<Sale> result=(invoice==null||invoice.isBlank())?sales.findAll(pageable):sales.findByInvoiceNumberContainingIgnoreCase(invoice.trim(),pageable);
        return result.map(this::toResponse);
    }

    @Transactional(readOnly=true) public SaleResponse get(Long id){return toResponse(find(id));}
    @Transactional(readOnly=true) public SaleResponse byInvoice(String invoice){Sale sale=sales.findByInvoiceNumber(invoice).orElseThrow(() -> new ResourceNotFoundException("Sale not found: "+invoice));return toResponse(sale);}

    @Transactional
    public SaleResponse cancel(Long id,String reason){
        Sale sale=find(id);
        if(sale.getSaleStatus()==SaleStatus.CANCELLED) throw new BusinessRuleException("Sale is already cancelled");
        if(sale.getCancelledAt()!=null) throw new BusinessRuleException("Sale is already cancelled");

        for(SaleItem item:sale.getItems()){
            MedicineBatch batch=batches.findByIdForUpdate(item.getMedicineBatchId()).orElseThrow(() -> new ResourceNotFoundException("Medicine batch not found: "+item.getMedicineBatchId()));
            batch.setQuantity(batch.getQuantity()+item.getQuantity()); batches.save(batch);
            Medicine medicine=medicines.findByIdForUpdate(item.getMedicineId()).orElseThrow(() -> new ResourceNotFoundException("Medicine not found: "+item.getMedicineId()));
            medicine.setQuantity(medicine.getQuantity()+item.getQuantity()); medicines.save(medicine);
        }
        sale.setSaleStatus(SaleStatus.CANCELLED); sale.setPaymentStatus(PaymentStatus.REFUNDED); sale.setCancelledAt(LocalDateTime.now()); sale.setCancelReason(reason==null||reason.isBlank()?"Cancelled by pharmacist":reason.trim());
        return toResponse(sales.save(sale));
    }

    private Sale find(Long id){return sales.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sale not found: "+id));}

    private String generateInvoiceNumber(){return "INV-"+LocalDate.now().getYear()+"-"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase();}

    private String makeRequestHash(SaleRequest request){
        try{StringBuilder b=new StringBuilder();b.append(request.customerId()).append('|').append(request.paymentMethod()).append('|').append(request.discountAmount());for(SaleItemRequest i:request.items())b.append('|').append(i.medicineId()).append(':').append(i.medicineBatchId()).append(':').append(i.quantity()).append(':').append(i.discount());MessageDigest digest=MessageDigest.getInstance("SHA-256");String hex=HexFormat.of().formatHex(digest.digest(b.toString().getBytes(StandardCharsets.UTF_8)));return "REQ-"+hex.substring(0,32);}catch(Exception e){throw new IllegalStateException(e);}
    }

    private SaleResponse toResponse(Sale sale){
        List<SaleItemResponse> items=sale.getItems().stream().map(i->new SaleItemResponse(i.getId(),i.getMedicineId(),i.getMedicineBatchId(),i.getMedicineName(),i.getBatchNumber(),i.getQuantity(),i.getUnitPrice(),i.getDiscount(),i.getGstPercentage(),i.getGstAmount(),i.getLineTotal())).toList();
        return new SaleResponse(sale.getId(),sale.getInvoiceNumber(),sale.getSaleDate(),sale.getCustomerId(),sale.getSubtotal(),sale.getDiscountAmount(),sale.getGstAmount(),sale.getTotalAmount(),sale.getPaymentMethod(),sale.getPaymentStatus(),sale.getSaleStatus(),sale.getCancelledAt(),sale.getCancelReason(),items);
    }

    @Transactional(readOnly=true)
    public DailySalesResponse dailyReport(LocalDate date){
        LocalDate reportDate=date==null?LocalDate.now():date;
        LocalDateTime start=reportDate.atStartOfDay();
        LocalDateTime end=reportDate.plusDays(1).atStartOfDay();
        java.util.List<Sale> completed=sales.findBySaleDateBetweenAndSaleStatus(start,end,SaleStatus.COMPLETED);
        BigDecimal revenue=completed.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);
        BigDecimal average=completed.isEmpty()?BigDecimal.ZERO:revenue.divide(BigDecimal.valueOf(completed.size()),2,RoundingMode.HALF_UP);
        return new DailySalesResponse(reportDate,completed.size(),revenue,average,topMedicines(completed,5));
    }

    @Transactional(readOnly=true)
    public MonthlySalesResponse monthlyReport(int year,int month){
        int reportYear=year>0?year:LocalDate.now().getYear();
        int reportMonth=month>0&&month<=12?month:LocalDate.now().getMonthValue();
        LocalDate startDate=LocalDate.of(reportYear,reportMonth,1);
        LocalDateTime start=startDate.atStartOfDay();
        LocalDateTime end=startDate.plusMonths(1).atStartOfDay();
        java.util.List<Sale> completed=sales.findBySaleDateBetweenAndSaleStatus(start,end,SaleStatus.COMPLETED);
        BigDecimal revenue=completed.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);
        BigDecimal average=completed.isEmpty()?BigDecimal.ZERO:revenue.divide(BigDecimal.valueOf(completed.size()),2,RoundingMode.HALF_UP);

        java.util.Map<LocalDate,java.util.List<Sale>> byDay=new java.util.TreeMap<>();
        for(Sale sale:completed){LocalDate day=sale.getSaleDate().toLocalDate();byDay.computeIfAbsent(day,k->new java.util.ArrayList<>()).add(sale);}
        java.util.List<DailySalesPointResponse> daily=new java.util.ArrayList<>();
        for(LocalDate day=startDate;day.isBefore(startDate.plusMonths(1));day=day.plusDays(1)){
            java.util.List<Sale> daySales=byDay.getOrDefault(day,java.util.List.of());
            BigDecimal dayRevenue=daySales.stream().map(Sale::getTotalAmount).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);
            daily.add(new DailySalesPointResponse(day,daySales.size(),dayRevenue));
        }
        return new MonthlySalesResponse(reportYear,reportMonth,completed.size(),revenue,average,daily,topMedicines(completed,5));
    }

    private java.util.List<TopMedicineResponse> topMedicines(java.util.List<Sale> salesList,int limit){
        java.util.Map<Long,TopAccumulator> totals=new java.util.HashMap<>();
        for(Sale sale:salesList){for(SaleItem item:sale.getItems()){
            TopAccumulator accumulator=totals.computeIfAbsent(item.getMedicineId(),id->new TopAccumulator(id,item.getMedicineName()));
            accumulator.quantity+=item.getQuantity(); accumulator.revenue=accumulator.revenue.add(item.getLineTotal()==null?BigDecimal.ZERO:item.getLineTotal());
        }}
        return totals.values().stream().sorted((a,b)->{int quantityCompare=Integer.compare(b.quantity,a.quantity);if(quantityCompare!=0)return quantityCompare;return b.revenue.compareTo(a.revenue);})
            .limit(limit).map(a->new TopMedicineResponse(a.medicineId,a.medicineName,a.quantity,a.revenue.setScale(2,RoundingMode.HALF_UP))).toList();
    }

    private static class TopAccumulator{private final Long medicineId;private final String medicineName;private int quantity;private BigDecimal revenue=BigDecimal.ZERO;private TopAccumulator(Long id,String name){medicineId=id;medicineName=name;}}

    @Transactional(readOnly=true)
    public Page<SaleResponse> search(String invoice, LocalDate dateFrom, LocalDate dateTo,int page,int size){
        Pageable pageable=PageRequest.of(page,size,Sort.by(Sort.Order.desc("saleDate"),Sort.Order.desc("id")));
        Page<Sale> result;
        if(dateFrom!=null||dateTo!=null){
            LocalDateTime start=(dateFrom==null?LocalDate.now().minusYears(100):dateFrom).atStartOfDay();
            LocalDateTime end=(dateTo==null?LocalDate.now().plusYears(100):dateTo.plusDays(1)).atStartOfDay();
            java.util.List<Sale> filtered=sales.findBySaleDateBetween(start,end).stream()
                .filter(s->invoice==null||invoice.isBlank()||s.getInvoiceNumber().toLowerCase().contains(invoice.trim().toLowerCase()))
                .sorted((a,b)->b.getSaleDate().compareTo(a.getSaleDate())).toList();
            int from=Math.min(page*size,filtered.size());int to=Math.min(from+size,filtered.size());
            result=new PageImpl<>(filtered.subList(from,to),pageable,filtered.size());
        }else result=(invoice==null||invoice.isBlank())?sales.findAll(pageable):sales.findByInvoiceNumberContainingIgnoreCase(invoice.trim(),pageable);
        return result.map(this::toResponse);
    }

}