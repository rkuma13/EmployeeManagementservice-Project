package com.pharmacypro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="medicines")
public class Medicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String name;
    @Column(unique=true, nullable=false) private String barcode;
    @Column(nullable=false) private String category;
    @Column(name="batch_number", nullable=false) private String batchNumber;
    @Column(name="expiry_date", nullable=false) private LocalDate expiryDate;
    @Column(name="purchase_price", nullable=false, precision=12, scale=2) private BigDecimal purchasePrice;
    @Column(name="selling_price", nullable=false, precision=12, scale=2) private BigDecimal sellingPrice;
    @Column(name="gst_percentage", nullable=false, precision=5, scale=2) private BigDecimal gstPercentage;
    @Column(nullable=false) private Integer quantity;
    @Column(name="minimum_stock_level", nullable=false) private Integer minimumStockLevel;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getBarcode(){return barcode;} public void setBarcode(String barcode){this.barcode=barcode;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public String getBatchNumber(){return batchNumber;} public void setBatchNumber(String batchNumber){this.batchNumber=batchNumber;}
    public LocalDate getExpiryDate(){return expiryDate;} public void setExpiryDate(LocalDate expiryDate){this.expiryDate=expiryDate;}
    public BigDecimal getPurchasePrice(){return purchasePrice;} public void setPurchasePrice(BigDecimal purchasePrice){this.purchasePrice=purchasePrice;}
    public BigDecimal getSellingPrice(){return sellingPrice;} public void setSellingPrice(BigDecimal sellingPrice){this.sellingPrice=sellingPrice;}
    public BigDecimal getGstPercentage(){return gstPercentage;} public void setGstPercentage(BigDecimal gstPercentage){this.gstPercentage=gstPercentage;}
    public Integer getQuantity(){return quantity;} public void setQuantity(Integer quantity){this.quantity=quantity;}
    public Integer getMinimumStockLevel(){return minimumStockLevel;} public void setMinimumStockLevel(Integer minimumStockLevel){this.minimumStockLevel=minimumStockLevel;}
}