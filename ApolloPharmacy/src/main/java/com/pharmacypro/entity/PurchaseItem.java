package com.pharmacypro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="purchase_items")
public class PurchaseItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="purchase_id", nullable=false)
    private Purchase purchase;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="medicine_id", nullable=false)
    private Medicine medicine;
    @Column(name="batch_number", nullable=false) private String batchNumber;
    @Column(name="expiry_date", nullable=false) private LocalDate expiryDate;
    @Column(nullable=false) private Integer quantity;
    @Column(name="purchase_price", nullable=false, precision=12, scale=2) private BigDecimal purchasePrice;
    @Column(name="gst_percentage", nullable=false, precision=5, scale=2) private BigDecimal gstPercentage;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal subtotal;
    @Column(name="gst_amount", nullable=false, precision=12, scale=2) private BigDecimal gstAmount;
    @Column(name="total_amount", nullable=false, precision=12, scale=2) private BigDecimal totalAmount;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Purchase getPurchase(){return purchase;} public void setPurchase(Purchase purchase){this.purchase=purchase;}
    public Medicine getMedicine(){return medicine;} public void setMedicine(Medicine medicine){this.medicine=medicine;}
    public String getBatchNumber(){return batchNumber;} public void setBatchNumber(String batchNumber){this.batchNumber=batchNumber;}
    public LocalDate getExpiryDate(){return expiryDate;} public void setExpiryDate(LocalDate expiryDate){this.expiryDate=expiryDate;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
    public BigDecimal getPurchasePrice(){return purchasePrice;} public void setPurchasePrice(BigDecimal purchasePrice){this.purchasePrice=purchasePrice;}
    public BigDecimal getGstPercentage(){return gstPercentage;} public void setGstPercentage(BigDecimal gstPercentage){this.gstPercentage=gstPercentage;}
    public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal subtotal){this.subtotal=subtotal;}
    public BigDecimal getGstAmount(){return gstAmount;} public void setGstAmount(BigDecimal gstAmount){this.gstAmount=gstAmount;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal totalAmount){this.totalAmount=totalAmount;}
}
