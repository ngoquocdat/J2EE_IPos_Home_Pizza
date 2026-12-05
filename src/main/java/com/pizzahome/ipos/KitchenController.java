package com.pizzahome.ipos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class KitchenController {

    private final Orders orders;
    private final Items items;
    private final OrderService orderService;

    KitchenController(Orders orders, Items items, OrderService orderService) {
        this.orders = orders;
        this.items = items;
        this.orderService = orderService;
    }

    @GetMapping("/kitchen")
    String kitchen(Model model) {
        List<SaleOrder> queue = orders.findByStageInOrderByCreatedAtAsc(
                List.of(Stage.CONFIRMED, Stage.PREPARING));
        Map<Long, List<OrderItem>> lines = new HashMap<>();
        for (SaleOrder order : queue) {
            lines.put(order.id, items.findByOrderIdOrderByIdAsc(order.id));
        }
        model.addAttribute("orders", queue);
        model.addAttribute("lines", lines);
        return "kitchen";
    }

    @PostMapping("/kitchen/{id}/start")
    String start(@PathVariable Long id) {
        orderService.advance(id, Stage.PREPARING);
        return "redirect:/kitchen";
    }

    @PostMapping("/kitchen/{id}/ready")
    String ready(@PathVariable Long id) {
        orderService.advance(id, Stage.READY);
        return "redirect:/kitchen";
    }
}
