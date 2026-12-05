package com.pizzahome.ipos;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:catalog_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CatalogTest {

    @Autowired
    private CatalogService catalog;

    @Autowired
    private Categories categories;

    @Autowired
    private MockMvc mvc;

    @Test
    void fivePerPage() {
        Page<Product> page = catalog.search("", null, 0, 5, "name");

        assertEquals(30, page.getTotalElements());
        assertEquals(6, page.getTotalPages());
        assertEquals(5, page.getNumberOfElements());
    }

    @Test
    void filterAndAscending() {
        Long categoryId = categories.findByName("Pizza").orElseThrow().id;

        Page<Product> page = catalog.search("L", categoryId, 0, 5, "priceAsc");

        assertTrue(page.getTotalElements() > 5);
        for (Product product : page) {
            assertTrue(product.name.toLowerCase(java.util.Locale.ROOT).contains("l"));
            assertEquals(categoryId, product.category.id);
        }
        List<Product> products = page.getContent();
        for (int index = 1; index < products.size(); index++) {
            assertTrue(products.get(index - 1).price.compareTo(products.get(index).price) <= 0);
        }
    }

    @Test
    void descendingAcrossPages() {
        Page<Product> first = catalog.search("", null, 0, 5, "priceDesc");
        Page<Product> second = catalog.search("", null, 1, 5, "priceDesc");

        assertTrue(first.getContent().getLast().price
                .compareTo(second.getContent().getFirst().price) >= 0);
        assertTrue(first.stream().noneMatch(product -> second.stream()
                .anyMatch(other -> product.id.equals(other.id))));
    }

    @Test
    void emptySearch() {
        Page<Product> result = catalog.search("NO_MATCH_123", null, 0, 5, "name");

        assertEquals(0, result.getTotalElements());
    }

    @Test
    void rejectInvalidParameters() {
        assertThrows(CatalogQueryException.class,
                () -> catalog.search("", null, -1, 5, "name"));
        assertThrows(CatalogQueryException.class,
                () -> catalog.search("", null, 0, 500, "name"));
        assertThrows(CatalogQueryException.class,
                () -> catalog.search("", null, 0, 5, "unknown"));
        assertThrows(CatalogQueryException.class,
                () -> catalog.search("", null, 99, 5, "name"));
    }

    @Test
    void httpRejectsInvalidSize() throws Exception {
        mvc.perform(get("/menu")
                        .param("size", "500")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Page size must be between 1 and 50")));
    }

    @Test
    void httpKeepsFilters() throws Exception {
        Long categoryId = categories.findByName("Pizza").orElseThrow().id;

        mvc.perform(get("/menu")
                        .param("q", "L")
                        .param("categoryId", categoryId.toString())
                        .param("sort", "priceDesc")
                        .param("size", "5")
                        .with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Showing 5 items")))
                .andExpect(content().string(containsString("sort=priceDesc")))
                .andExpect(content().string(containsString("categoryId=" + categoryId)));
    }
}
