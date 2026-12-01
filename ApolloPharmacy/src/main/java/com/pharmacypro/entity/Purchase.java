package com.pharmacypro.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="purchases")
public class Purchase {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="invoice_number", unique=true, nullable=false) private String invoiceNumber;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="supplier_id", nullable=false)
    private Supplier supplier;
    @OneToMany(mappedBy="purchase", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<PurchaseItem> items=new ArrayList<>();
    @Enumerated(EnumType.STRING) @Column(nullable=false) private PurchaseStatus status=PurchaseStatus.DRAFT;
    @Column(name="purchase_date", nullable=false) private LocalDate purchaseDate=LocalDate.now();
    @Column(precision=12, scale=2) private BigDecimal subtotal=BigDecimal.ZERO;
    @Column(name="gst_amount", precision=12, scale=2) private BigDecimal gstAmount=BigDecimal.ZERO;
    @Column(name="total_amount", precision=12, scale=2) private BigDecimal totalAmount=BigDecimal.ZERO;

    public void addItem(PurchaseItem item){items.add(item); item.setPurchase(this);}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getInvoiceNumber(){return invoiceNumber;} public void setInvoiceNumber(String invoiceNumber){this.invoiceNumber=invoiceNumber;}
    public Supplier getSupplier(){return supplier;} public void setSupplier(Supplier supplier){this.supplier=supplier;}
    public List<PurchaseItem> getItems(){return items;} public void setItems(List<PurchaseItem> items){this.items=items;}
    public PurchaseStatus getStatus(){return status;} public void setStatus(PurchaseStatus status){this.status=status;}
    public LocalDate getPurchaseDate(){return purchaseDate;} public void setPurchaseDate(LocalDate purchaseDate){this.purchaseDate=purchaseDate;}
    public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal subtotal){this.subtotal=subtotal;}
    public BigDecimal getGstAmount(){return gstAmount;} public void setGstAmount(BigDecimal gstAmount){this.gstAmount=gstAmount;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal totalAmount){this.totalAmount=totalAmount;}
}
