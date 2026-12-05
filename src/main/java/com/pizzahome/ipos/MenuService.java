package com.pizzahome.ipos;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class MenuService {

    private final Categories categories;
    private final Products products;

    MenuService(Categories categories, Products products) {
        this.categories = categories;
        this.products = products;
    }

    public void createCategory(String name) {
        String trimmedName = name.trim();
        if (name.isBlank() || name.length() > 80
                || categories.findByName(trimmedName).isPresent()) {
            throw new IllegalArgumentException("Invalid or duplicate category");
        }
        categories.save(new Category(trimmedName));
    }

    public void saveProduct(Long id, ProductForm form) {
        Category category = categories.findById(form.categoryId()).orElseThrow();
        Product product;

        if (id == null) {
            product = new Product(form.name().trim(), category, form.price());
        } else {
            product = products.findById(id).orElseThrow();
            product.name = form.name().trim();
            product.category = category;
            product.price = form.price();
        }

        products.save(product);
    }

    public void toggleProduct(Long id) {
        Product product = products.findById(id).orElseThrow();
        product.active = !product.active;
    }
}
