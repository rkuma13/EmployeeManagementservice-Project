package com.pharmacypro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="sale_items")
public class SaleItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="sale_id",nullable=false)
    private Sale sale;
    @Column(name="medicine_id",nullable=false) private Long medicineId;
    @Column(name="medicine_batch_id",nullable=false) private Long medicineBatchId;
    @Column(name="medicine_name_snapshot",nullable=false) private String medicineNameSnapshot;
    @Column(name="batch_number_snapshot",nullable=false) private String batchNumberSnapshot;
    @Column(nullable=false) private Integer quantity;
    @Column(name="unit_price",nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal discount=BigDecimal.ZERO;
    @Column(name="gst_percentage",nullable=false,precision=5,scale=2) private BigDecimal gstPercentage;
    @Column(name="gst_amount",nullable=false,precision=12,scale=2) private BigDecimal gstAmount;
    @Column(name="line_total",nullable=false,precision=12,scale=2) private BigDecimal lineTotal;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Sale getSale(){return sale;} public void setSale(Sale sale){this.sale=sale;}
    public Long getMedicineId(){return medicineId;} public void setMedicineId(Long medicineId){this.medicineId=medicineId;}
    public Long getMedicineBatchId(){return medicineBatchId;} public void setMedicineBatchId(Long medicineBatchId){this.medicineBatchId=medicineBatchId;}
    public String getMedicineNameSnapshot(){return medicineNameSnapshot;} public void setMedicineNameSnapshot(String medicineNameSnapshot){this.medicineNameSnapshot=medicineNameSnapshot;}
    public String getBatchNumberSnapshot(){return batchNumberSnapshot;} public void setBatchNumberSnapshot(String batchNumberSnapshot){this.batchNumberSnapshot=batchNumberSnapshot;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal unitPrice){this.unitPrice=unitPrice;}
    public BigDecimal getDiscount(){return discount;} public void setDiscount(BigDecimal discount){this.discount=discount;}
    public BigDecimal getGstPercentage(){return gstPercentage;} public void setGstPercentage(BigDecimal gstPercentage){this.gstPercentage=gstPercentage;}
    public BigDecimal getGstAmount(){return gstAmount;} public void setGstAmount(BigDecimal gstAmount){this.gstAmount=gstAmount;}
    public BigDecimal getLineTotal(){return lineTotal;} public void setLineTotal(BigDecimal lineTotal){this.lineTotal=lineTotal;}
    public String getMedicineName(){return medicineNameSnapshot;} public void setMedicineName(String value){this.medicineNameSnapshot=value;}
    public String getBatchNumber(){return batchNumberSnapshot;} public void setBatchNumber(String value){this.batchNumberSnapshot=value;}
    public BigDecimal getDiscountAmount(){return discount;} public void setDiscountAmount(BigDecimal value){this.discount=value;}
}