package com.pizzahome.ipos;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
enum Stage { DRAFT, CONFIRMED, PREPARING, READY, SERVED, COMPLETED, CANCELLED }
enum Method { CASH, TRANSFER }
@Entity @Table(name="categories")
class Category {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,unique=true) String name;
 protected Category(){} Category(String name){this.name=name;}
 public Long getId(){return id;} public String getName(){return name;}
}
@Entity @Table(name="products")
class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) String name;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) Category category;
 @Column(nullable=false,precision=15,scale=0) BigDecimal price;
 boolean active=true;
 protected Product(){} Product(String n,Category c,BigDecimal p){name=n;category=c;price=p;}
 public Long getId(){return id;} public String getName(){return name;} public Category getCategory(){return category;} public BigDecimal getPrice(){return price;} public boolean isActive(){return active;}
}
@Entity @Table(name="restaurant_tables")
class DiningTable {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,unique=true) String name;
 boolean occupied;
 @Version long version;
 protected DiningTable(){} DiningTable(String n){name=n;}
 public Long getId(){return id;} public String getName(){return name;} public boolean isOccupied(){return occupied;}
}
@Entity @Table(name="sales_orders")
class SaleOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(fetch=FetchType.EAGER) DiningTable diningTable;
 @Enumerated(EnumType.STRING) @Column(nullable=false) Stage stage=Stage.DRAFT;
 @Column(nullable=false) String createdBy;
 @Column(nullable=false) LocalDateTime createdAt=LocalDateTime.now();
 LocalDateTime paidAt;
 @Enumerated(EnumType.STRING) Method paymentMethod;
 @Column(precision=15,scale=0) BigDecimal paidAmount;
 @Version long version;
 protected SaleOrder(){} SaleOrder(DiningTable t,String u){diningTable=t;createdBy=u;}
 public Long getId(){return id;} public DiningTable getDiningTable(){return diningTable;} public Stage getStage(){return stage;} public String getCreatedBy(){return createdBy;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getPaidAt(){return paidAt;} public Method getPaymentMethod(){return paymentMethod;} public BigDecimal getPaidAmount(){return paidAmount;}
}
@Entity @Table(name="order_items")
class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false) SaleOrder order;
 @ManyToOne(optional=false) Product product;
 @Column(nullable=false) String productName;
 @Column(nullable=false,precision=15,scale=0) BigDecimal unitPrice;
 int quantity;
 @Column(length=250) String note;
 protected OrderItem(){} OrderItem(SaleOrder o,Product p,int q,String n){order=o;product=p;productName=p.name;unitPrice=p.price;quantity=q;note=n;}
 public Long getId(){return id;} public String getProductName(){return productName;} public BigDecimal getUnitPrice(){return unitPrice;} public int getQuantity(){return quantity;} public String getNote(){return note;} public BigDecimal getSubtotal(){return unitPrice.multiply(BigDecimal.valueOf(quantity));}
}
@Entity @Table(name="staff_accounts")
class Staff {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,unique=true) String username;
 @Column(nullable=false) String password;
 @Column(nullable=false) String role;
 boolean enabled=true;
 protected Staff(){} Staff(String u,String p,String r){username=u;password=p;role=r;}
 public Long getId(){return id;} public String getUsername(){return username;} public String getRole(){return role;} public boolean isEnabled(){return enabled;}
}
