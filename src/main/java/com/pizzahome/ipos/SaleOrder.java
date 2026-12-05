package com.pizzahome.ipos;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.Version;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sales_orders")
class SaleOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    DiningTable diningTable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    Stage stage = Stage.DRAFT;

    @Column(nullable = false)
    String createdBy;

    @Column(nullable = false)
    LocalDateTime createdAt = LocalDateTime.now();

    LocalDateTime paidAt;

    @Enumerated(EnumType.STRING)
    Method paymentMethod;

    @Column(precision = 15, scale = 0)
    BigDecimal paidAmount;

    @Version
    long version;

    protected SaleOrder() {
    }

    SaleOrder(DiningTable diningTable, String createdBy) {
        this.diningTable = diningTable;
        this.createdBy = createdBy;
    }

    public Long getId() {
        return id;
    }

    public DiningTable getDiningTable() {
        return diningTable;
    }

    public Stage getStage() {
        return stage;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public Method getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
}
