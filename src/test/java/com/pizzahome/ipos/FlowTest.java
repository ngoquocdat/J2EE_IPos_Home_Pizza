package com.pizzahome.ipos;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ipos_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class FlowTest {

    @Autowired
    private OrderService service;

    @Autowired
    private Orders orders;

    @Autowired
    private Tables tables;

    @Autowired
    private Products products;

    @Autowired
    private Items items;

    @Autowired
    private MockMvc mvc;

    @Test
    void completeDineInFlow() {
        DiningTable table = tables.findAll().getFirst();
        Product product = products.findAll().getFirst();
        Long orderId = service.open(table.id, "waiter");

        assertTrue(tables.findById(table.id).orElseThrow().occupied);
        assertThrows(IllegalArgumentException.class, () -> service.open(table.id, "other"));

        service.add(orderId, product.id, 2, "no onion");
        assertEquals(0, product.price.multiply(BigDecimal.TWO).compareTo(service.total(orderId)));

        prepareAndServe(orderId);
        service.pay(orderId, Method.CASH);

        assertEquals(Stage.COMPLETED, orders.findById(orderId).orElseThrow().stage);
        assertFalse(tables.findById(table.id).orElseThrow().occupied);
        assertThrows(IllegalArgumentException.class, () -> service.pay(orderId, Method.CASH));
    }

    @Test
    void emptyOrderRejected() {
        Long orderId = service.open(null, "waiter");

        assertThrows(IllegalArgumentException.class, () -> service.advance(orderId, Stage.CONFIRMED));
    }

    @Test
    void invalidQuantityRejected() {
        Long orderId = service.open(null, "waiter");
        Long productId = products.findAll().getFirst().id;

        assertThrows(IllegalArgumentException.class, () -> service.add(orderId, productId, 0, ""));
    }

    @Test
    void cancelReleasesTable() {
        DiningTable table = tables.findAll().getFirst();
        Long orderId = service.open(table.id, "waiter");

        service.cancel(orderId);

        assertFalse(tables.findById(table.id).orElseThrow().occupied);
        assertEquals(Stage.CANCELLED, orders.findById(orderId).orElseThrow().stage);
    }

    @Test
    void cartQuantityAndRemoval() {
        Long orderId = service.open(null, "waiter");
        Product product = products.findAll().getFirst();
        service.add(orderId, product.id, 1, "");
        OrderItem item = items.findByOrderIdOrderByIdAsc(orderId).getFirst();

        service.changeQuantity(orderId, item.id, 3);

        assertEquals(0, product.price.multiply(BigDecimal.valueOf(3)).compareTo(service.total(orderId)));

        service.changeQuantity(orderId, item.id, 0);

        assertTrue(items.findByOrderIdOrderByIdAsc(orderId).isEmpty());
    }

    @Test
    void anonymousRedirects() throws Exception {
        mvc.perform(get("/pos")).andExpect(status().is3xxRedirection());
    }

    @Test
    void waiterCannotPay() throws Exception {
        mvc.perform(post("/orders/1/pay")
                        .with(user("waiter").roles("WAITER"))
                        .with(csrf())
                        .param("method", "CASH"))
                .andExpect(status().isForbidden());
    }

    @Test
    void kitchenCannotAccessMenu() throws Exception {
        mvc.perform(get("/menu").with(user("kitchen").roles("KITCHEN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void csrfRequired() throws Exception {
        mvc.perform(post("/pos/open").with(user("waiter").roles("WAITER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void renderCorePages() throws Exception {
        mvc.perform(get("/pos").with(user("waiter").roles("WAITER")))
                .andExpect(status().isOk());
        mvc.perform(get("/menu").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
        mvc.perform(get("/kitchen").with(user("kitchen").roles("KITCHEN")))
                .andExpect(status().isOk());
        mvc.perform(get("/reports").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk());
        mvc.perform(get("/staff").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void renderOrderAndInvoice() throws Exception {
        Long orderId = service.open(null, "waiter");
        service.add(orderId, products.findAll().getFirst().id, 1, "");

        mvc.perform(get("/orders/" + orderId).with(user("waiter").roles("WAITER")))
                .andExpect(status().isOk());

        prepareAndServe(orderId);
        service.pay(orderId, Method.TRANSFER);

        mvc.perform(get("/orders/" + orderId + "/invoice")
                        .with(user("cashier").roles("CASHIER")))
                .andExpect(status().isOk());
    }

    private void prepareAndServe(Long orderId) {
        List<Stage> stages = List.of(Stage.CONFIRMED, Stage.PREPARING, Stage.READY, Stage.SERVED);
        for (Stage stage : stages) {
            service.advance(orderId, stage);
        }
    }
}
