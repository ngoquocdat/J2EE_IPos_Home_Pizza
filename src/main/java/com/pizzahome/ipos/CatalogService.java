package com.pizzahome.ipos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class CatalogService {

    private static final int MAX_PAGE = 10_000;
    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_KEYWORD_LENGTH = 120;

    private final Products products;

    CatalogService(Products products) {
        this.products = products;
    }

    Page<Product> search(String q, Long categoryId, int page, int size, String sort) {
        validateQuery(q, page, size);
        Sort ordering = resolveSort(sort);

        Pageable pageable = PageRequest.of(page, size, ordering.and(Sort.by("id")));
        String keyword = q.trim();
        Page<Product> result;

        if (categoryId == null) {
            result = products.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            result = products.findByNameContainingIgnoreCaseAndCategoryId(
                    keyword, categoryId, pageable);
        }

        if (page > 0 && page >= result.getTotalPages()) {
            throw new CatalogQueryException("Page does not exist; return to the first page");
        }
        return result;
    }

    private void validateQuery(String keyword, int page, int size) {
        if (page < 0 || page > MAX_PAGE) {
            throw new CatalogQueryException("Page must be between 0 and 10000");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new CatalogQueryException("Page size must be between 1 and 50");
        }
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            throw new CatalogQueryException("Keyword must not exceed 120 characters");
        }
    }

    private Sort resolveSort(String sort) {
        return switch (sort) {
            case "name" -> Sort.by("name").ascending();
            case "priceAsc" -> Sort.by("price").ascending();
            case "priceDesc" -> Sort.by("price").descending();
            default -> throw new CatalogQueryException("Invalid sort option");
        };
    }
}
