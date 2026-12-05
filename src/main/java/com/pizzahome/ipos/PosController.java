package com.pizzahome.ipos;

import java.security.Principal;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class PosController {

    private final Tables tables;
    private final Orders orders;
    private final Products products;
    private final Items items;
    private final OrderService orderService;

    PosController(Tables tables, Orders orders, Products products,
                  Items items, OrderService orderService) {
        this.tables = tables;
        this.orders = orders;
        this.products = products;
        this.items = items;
        this.orderService = orderService;
    }

    @GetMapping("/pos")
    String pos(Model model) {
        model.addAttribute("tables", tables.findAll(Sort.by("id")));
        model.addAttribute("orders", orders.findAllByOrderByCreatedAtDesc());
        return "pos";
    }

    @PostMapping("/pos/open")
    String open(@RequestParam(required = false) Long tableId, Principal principal) {
        Long orderId = orderService.open(tableId, principal.getName());
        return "redirect:/orders/" + orderId;
    }

    @GetMapping("/orders/{id}")
    String order(@PathVariable Long id,
                 @RequestParam(defaultValue = "") String q,
                 @RequestParam(defaultValue = "0") int page,
                 Model model) {
        addOrderDetails(id, model);
        PageRequest pageable = PageRequest.of(Math.max(0, page), 12, Sort.by("name"));
        model.addAttribute("products",
                products.findByActiveTrueAndNameContainingIgnoreCase(q, pageable));
        model.addAttribute("q", q);
        return "order";
    }

    @PostMapping("/orders/{id}/add")
    String add(@PathVariable Long id, @RequestParam Long productId,
               @RequestParam int qty, @RequestParam(defaultValue = "") String note) {
        orderService.add(id, productId, qty, note);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/quantity")
    String quantity(@PathVariable Long id, @RequestParam Long itemId,
                    @RequestParam int qty) {
        orderService.changeQuantity(id, itemId, qty);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/confirm")
    String confirm(@PathVariable Long id) {
        orderService.advance(id, Stage.CONFIRMED);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/serve")
    String serve(@PathVariable Long id) {
        orderService.advance(id, Stage.SERVED);
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/cancel")
    String cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return "redirect:/pos";
    }

    @PostMapping("/orders/{id}/pay")
    String pay(@PathVariable Long id, @RequestParam Method method) {
        orderService.pay(id, method);
        return "redirect:/orders/" + id + "/invoice";
    }

    @GetMapping("/orders/{id}/invoice")
    String invoice(@PathVariable Long id, Model model) {
        SaleOrder order = orders.findById(id).orElseThrow();
        if (order.stage != Stage.COMPLETED) {
            throw new IllegalArgumentException("Order not paid");
        }
        addOrderDetails(id, model);
        return "invoice";
    }

    private void addOrderDetails(Long orderId, Model model) {
        SaleOrder order = orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        model.addAttribute("order", order);
        model.addAttribute("items", items.findByOrderIdOrderByIdAsc(orderId));
        model.addAttribute("total", orderService.total(orderId));
    }
}
