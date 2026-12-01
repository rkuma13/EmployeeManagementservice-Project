package com.pharmacypro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="sales", indexes=@Index(name="idx_sale_invoice", columnList="invoice_number"))
public class Sale {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="invoice_number",nullable=false,unique=true) private String invoiceNumber;
    @Column(name="sale_date",nullable=false) private LocalDateTime saleDate=LocalDateTime.now();
    @Column(name="customer_id") private Long customerId;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal=BigDecimal.ZERO;
    @Column(name="discount_amount",nullable=false,precision=12,scale=2) private BigDecimal discountAmount=BigDecimal.ZERO;
    @Column(name="gst_amount",nullable=false,precision=12,scale=2) private BigDecimal gstAmount=BigDecimal.ZERO;
    @Column(name="total_amount",nullable=false,precision=12,scale=2) private BigDecimal totalAmount=BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(name="payment_method",nullable=false) private PaymentMethod paymentMethod;
    @Enumerated(EnumType.STRING) @Column(name="payment_status",nullable=false) private PaymentStatus paymentStatus=PaymentStatus.PAID;
    @Enumerated(EnumType.STRING) @Column(name="sale_status",nullable=false) private SaleStatus saleStatus=SaleStatus.COMPLETED;
    @Column(name="idempotency_key",unique=true) private String idempotencyKey;
    @Column(name="cancelled_at") private LocalDateTime cancelledAt;
    @Column(name="cancel_reason",length=500) private String cancelReason;
    @OneToMany(mappedBy="sale",cascade=CascadeType.ALL,orphanRemoval=true)
    private List<SaleItem> items=new ArrayList<>();
    @Column(name="created_at",nullable=true,updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=true) private LocalDateTime updatedAt;

    public void addItem(SaleItem item){items.add(item);item.setSale(this);}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getInvoiceNumber(){return invoiceNumber;} public void setInvoiceNumber(String invoiceNumber){this.invoiceNumber=invoiceNumber;}
    public LocalDateTime getSaleDate(){return saleDate;} public void setSaleDate(LocalDateTime saleDate){this.saleDate=saleDate;}
    public Long getCustomerId(){return customerId;} public void setCustomerId(Long customerId){this.customerId=customerId;}
    public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal subtotal){this.subtotal=subtotal;}
    public BigDecimal getDiscountAmount(){return discountAmount;} public void setDiscountAmount(BigDecimal discountAmount){this.discountAmount=discountAmount;}
    public BigDecimal getGstAmount(){return gstAmount;} public void setGstAmount(BigDecimal gstAmount){this.gstAmount=gstAmount;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal totalAmount){this.totalAmount=totalAmount;}
    public PaymentMethod getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(PaymentMethod paymentMethod){this.paymentMethod=paymentMethod;}
    public PaymentStatus getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(PaymentStatus paymentStatus){this.paymentStatus=paymentStatus;}
    public SaleStatus getSaleStatus(){return saleStatus;} public void setSaleStatus(SaleStatus saleStatus){this.saleStatus=saleStatus;}
    public String getIdempotencyKey(){return idempotencyKey;} public void setIdempotencyKey(String idempotencyKey){this.idempotencyKey=idempotencyKey;}
    public LocalDateTime getCancelledAt(){return cancelledAt;} public void setCancelledAt(LocalDateTime cancelledAt){this.cancelledAt=cancelledAt;}
    public String getCancelReason(){return cancelReason;} public void setCancelReason(String cancelReason){this.cancelReason=cancelReason;}
    public List<SaleItem> getItems(){return items;} public void setItems(List<SaleItem> items){this.items=items;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime updatedAt){this.updatedAt=updatedAt;}

    @PrePersist
    protected void onCreate(){
        LocalDateTime now=LocalDateTime.now();
        createdAt=now;
        updatedAt=now;
        if(saleDate==null)saleDate=now;
    }
    @PreUpdate
    protected void onUpdate(){
        updatedAt=LocalDateTime.now();
    }
}