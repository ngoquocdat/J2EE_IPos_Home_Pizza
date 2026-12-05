package com.pizzahome.ipos;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class WebController {

    private final Categories categories;
    private final CatalogService catalog;
    private final MenuService menuService;

    WebController(Categories categories, CatalogService catalog, MenuService menuService) {
        this.categories = categories;
        this.catalog = catalog;
        this.menuService = menuService;
    }

    @GetMapping("/login")
    String login() {
        return "login";
    }

    @GetMapping("/")
    String home() {
        return "home";
    }

    @GetMapping("/menu")
    String menu(@RequestParam(defaultValue = "") String q,
                @RequestParam(required = false) Long categoryId,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "5") int size,
                @RequestParam(defaultValue = "name") String sort,
                Model model) {
        Page<Product> result = catalog.search(q, categoryId, page, size, sort);
        model.addAttribute("products", result);
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("q", q);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sort", sort);
        model.addAttribute("size", size);
        return "menu";
    }

    @PostMapping("/menu/category")
    String category(@RequestParam String name) {
        menuService.createCategory(name);
        return "redirect:/menu";
    }

    @PostMapping("/menu/product")
    String product(@RequestParam(required = false) Long id,
                   @Valid @ModelAttribute ProductForm form,
                   BindingResult errors) {
        if (errors.hasErrors()) {
            throw new IllegalArgumentException("Invalid product name, category or price");
        }
        menuService.saveProduct(id, form);
        return "redirect:/menu";
    }

    @PostMapping("/menu/{id}/toggle")
    String toggle(@PathVariable Long id) {
        menuService.toggleProduct(id);
        return "redirect:/menu";
    }
}
