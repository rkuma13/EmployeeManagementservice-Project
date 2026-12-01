package com.pharmacypro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="medicine_batches", uniqueConstraints=@UniqueConstraint(columnNames={"medicine_id","batch_number"}))
public class MedicineBatch {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="medicine_id", nullable=false)
    private Medicine medicine;
    @Column(name="batch_number", nullable=false) private String batchNumber;
    @Column(name="expiry_date", nullable=false) private LocalDate expiryDate;
    @Column(name="purchase_price", nullable=false, precision=12, scale=2) private BigDecimal purchasePrice;
    @Column(nullable=false) private Integer quantity;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Medicine getMedicine(){return medicine;} public void setMedicine(Medicine medicine){this.medicine=medicine;}
    public String getBatchNumber(){return batchNumber;} public void setBatchNumber(String batchNumber){this.batchNumber=batchNumber;}
    public LocalDate getExpiryDate(){return expiryDate;} public void setExpiryDate(LocalDate expiryDate){this.expiryDate=expiryDate;}
    public BigDecimal getPurchasePrice(){return purchasePrice;} public void setPurchasePrice(BigDecimal purchasePrice){this.purchasePrice=purchasePrice;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
}
