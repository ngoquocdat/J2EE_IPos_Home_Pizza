package com.pizzahome.ipos;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderServiceTest {

    @Test
    void subtotalUsesSnapshot() {
        Category category = new Category("Pizza");
        Product product = new Product("M", category, new BigDecimal("159000"));
        OrderItem item = new OrderItem(new SaleOrder(null, "waiter"), product, 2, "");

        product.price = new BigDecimal("200000");

        assertEquals(new BigDecimal("318000"), item.getSubtotal());
    }

    @Test
    void orderStartsDraft() {
        SaleOrder order = new SaleOrder(null, "waiter");

        assertEquals(Stage.DRAFT, order.getStage());
    }
}
