package com.pizzahome.ipos;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly=true)
class CatalogService {
 private final Products products;
 CatalogService(Products products){this.products=products;}

 Page<Product> search(String q, Long categoryId, int page, int size, String sort){
  if(page<0 || page>10000) throw new CatalogQueryException("Page must be between 0 and 10000");
  if(size<1 || size>50) throw new CatalogQueryException("Page size must be between 1 and 50");
  if(q.length()>120) throw new CatalogQueryException("Keyword must not exceed 120 characters");
  Sort ordering=switch(sort){
   case "name" -> Sort.by("name").ascending();
   case "priceAsc" -> Sort.by("price").ascending();
   case "priceDesc" -> Sort.by("price").descending();
   default -> throw new CatalogQueryException("Invalid sort option");
  };
  Pageable pageable=PageRequest.of(page,size,ordering.and(Sort.by("id")));
  Page<Product> result=categoryId==null
      ? products.findByNameContainingIgnoreCase(q.trim(),pageable)
      : products.findByNameContainingIgnoreCaseAndCategoryId(q.trim(),categoryId,pageable);
  if(page>0 && page>=result.getTotalPages())
    throw new CatalogQueryException("Page does not exist; return to the first page");
  return result;
 }
}
class CatalogQueryException extends RuntimeException {
 CatalogQueryException(String message){super(message);}
}
