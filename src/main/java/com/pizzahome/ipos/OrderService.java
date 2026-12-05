package com.pizzahome.ipos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {

    private static final int MAX_QUANTITY = 99;
    private static final int MAX_NOTE_LENGTH = 250;

    private final Orders orders;
    private final Tables tables;
    private final Products products;
    private final Items items;

    OrderService(Orders orders, Tables tables, Products products, Items items) {
        this.orders = orders;
        this.tables = tables;
        this.products = products;
        this.items = items;
    }

    public Long open(Long tableId, String username) {
        DiningTable table = null;
        if (tableId != null) {
            table = tables.lock(tableId)
                    .orElseThrow(() -> new IllegalArgumentException("Table not found"));
            if (table.occupied) {
                throw new IllegalArgumentException("Table occupied");
            }
            table.occupied = true;
        }

        return orders.save(new SaleOrder(table, username)).id;
    }

    public void add(Long orderId, Long productId, int quantity, String note) {
        SaleOrder order = findLockedOrder(orderId);
        requireStage(order, Stage.DRAFT);

        if (quantity < 1 || quantity > MAX_QUANTITY
                || (note != null && note.length() > MAX_NOTE_LENGTH)) {
            throw new IllegalArgumentException("Invalid quantity or note");
        }

        Product product = products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (!product.active) {
            throw new IllegalArgumentException("Product unavailable");
        }

        items.save(new OrderItem(order, product, quantity, note));
    }

    public void changeQuantity(Long orderId, Long itemId, int quantity) {
        SaleOrder order = findLockedOrder(orderId);
        requireStage(order, Stage.DRAFT);

        OrderItem item = items.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));
        if (!item.order.id.equals(orderId) || quantity < 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Invalid item or quantity");
        }

        if (quantity == 0) {
            items.delete(item);
        } else {
            item.quantity = quantity;
        }
    }

    public void advance(Long orderId, Stage next) {
        SaleOrder order = findLockedOrder(orderId);
        Stage expected = switch (next) {
            case CONFIRMED -> Stage.DRAFT;
            case PREPARING -> Stage.CONFIRMED;
            case READY -> Stage.PREPARING;
            case SERVED -> Stage.READY;
            default -> throw new IllegalArgumentException("Invalid transition");
        };

        requireStage(order, expected);
        if (next == Stage.CONFIRMED && items.findByOrderIdOrderByIdAsc(orderId).isEmpty()) {
            throw new IllegalArgumentException("Empty order");
        }
        order.stage = next;
    }

    public void pay(Long orderId, Method method) {
        SaleOrder order = findLockedOrder(orderId);
        requireStage(order, Stage.SERVED);
        if (method == null) {
            throw new IllegalArgumentException("Payment method required");
        }

        BigDecimal amount = total(orderId);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Invalid total");
        }

        order.paidAmount = amount;
        order.paymentMethod = method;
        order.paidAt = LocalDateTime.now();
        order.stage = Stage.COMPLETED;
        releaseTable(order);
    }

    public void cancel(Long orderId) {
        SaleOrder order = findLockedOrder(orderId);
        if (order.stage != Stage.DRAFT && order.stage != Stage.CONFIRMED) {
            throw new IllegalArgumentException("Cannot cancel after preparation");
        }

        order.stage = Stage.CANCELLED;
        releaseTable(order);
    }

    @Transactional(readOnly = true)
    public BigDecimal total(Long orderId) {
        return items.findByOrderIdOrderByIdAsc(orderId).stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private SaleOrder findLockedOrder(Long orderId) {
        return orders.lock(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    private void requireStage(SaleOrder order, Stage expected) {
        if (order.stage != expected) {
            throw new IllegalArgumentException("Expected " + expected + ", got " + order.stage);
        }
    }

    private void releaseTable(SaleOrder order) {
        if (order.diningTable != null) {
            DiningTable table = tables.lock(order.diningTable.id).orElseThrow();
            table.occupied = false;
        }
    }
}
