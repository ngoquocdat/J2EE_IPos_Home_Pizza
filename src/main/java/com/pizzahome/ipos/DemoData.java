package com.pizzahome.ipos;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
class DemoData {

    private static final int TABLE_COUNT = 8;
    private static final String DEMO_PASSWORD = "Demo123!";
    private static final List<String> ROLES =
            List.of("ADMIN", "MANAGER", "CASHIER", "WAITER", "KITCHEN");

    @Bean
    CommandLineRunner seed(Categories categories, Products products, Tables tables,
                           StaffAccounts accounts, PasswordEncoder encoder) {
        return args -> {
            seedMenu(categories, products);
            seedTables(tables);
            seedAccounts(accounts, encoder);
        };
    }

    private void seedMenu(Categories categories, Products products) {
        if (products.count() > 4) {
            return;
        }

        Category pizza = findOrCreateCategory(categories, "Pizza");
        Category drinks = findOrCreateCategory(categories, "Drinks");
        Category sides = findOrCreateCategory(categories, "Sides");

        Set<String> existingNames = products.findAll().stream()
                .map(Product::getName)
                .collect(Collectors.toSet());

        List<Product> menu = List.of(
                product("Margherita M", pizza, 159_000),
                product("Pepperoni L", pizza, 189_000),
                product("Seafood L", pizza, 229_000),
                product("Hawaiian M", pizza, 149_000),
                product("Four Cheese M", pizza, 169_000),
                product("BBQ Chicken M", pizza, 179_000),
                product("Vegetarian M", pizza, 139_000),
                product("Beef M", pizza, 199_000),
                product("Mushroom M", pizza, 129_000),
                product("Sausage M", pizza, 159_000),
                product("Spicy Salami L", pizza, 209_000),
                product("Truffle M", pizza, 249_000),
                product("Pesto Chicken L", pizza, 219_000),
                product("Tuna L", pizza, 189_000),
                product("Bacon L", pizza, 199_000),
                product("Garlic Chicken L", pizza, 209_000),
                product("Supreme L", pizza, 239_000),
                product("Spinach Feta M", pizza, 149_000),
                product("Burrata L", pizza, 259_000),
                product("Meat Lovers L", pizza, 269_000),
                product("Coca Cola", drinks, 25_000),
                product("Sprite", drinks, 25_000),
                product("Orange Juice", drinks, 45_000),
                product("Lemon Tea", drinks, 35_000),
                product("Mineral Water", drinks, 15_000),
                product("Garlic Bread", sides, 59_000),
                product("French Fries", sides, 49_000),
                product("Chicken Wings", sides, 89_000),
                product("Caesar Salad", sides, 79_000),
                product("Mozzarella Sticks", sides, 69_000));

        for (Product item : menu) {
            if (existingNames.add(item.getName())) {
                products.save(item);
            }
        }
    }

    private Category findOrCreateCategory(Categories categories, String name) {
        return categories.findByName(name)
                .orElseGet(() -> categories.save(new Category(name)));
    }

    private Product product(String name, Category category, long price) {
        return new Product(name, category, BigDecimal.valueOf(price));
    }

    private void seedTables(Tables tables) {
        if (tables.count() != 0) {
            return;
        }

        for (int number = 1; number <= TABLE_COUNT; number++) {
            tables.save(new DiningTable("Table " + number));
        }
    }

    private void seedAccounts(StaffAccounts accounts, PasswordEncoder encoder) {
        for (String role : ROLES) {
            String username = role.toLowerCase(Locale.ROOT);
            if (accounts.findByUsername(username).isEmpty()) {
                accounts.save(new Staff(username, encoder.encode(DEMO_PASSWORD), role));
            }
        }
    }
}
