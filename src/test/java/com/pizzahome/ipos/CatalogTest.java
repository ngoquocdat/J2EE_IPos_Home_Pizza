package com.pizzahome.ipos;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:catalog_test;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class CatalogTest {
 @Autowired CatalogService catalog; @Autowired Categories categories; @Autowired MockMvc mvc;
 @Test void fivePerPage(){var p=catalog.search("",null,0,5,"name");assertEquals(30,p.getTotalElements());assertEquals(6,p.getTotalPages());assertEquals(5,p.getNumberOfElements());}
 @Test void filterAndAscending(){var id=categories.findByName("Pizza").orElseThrow().id;var p=catalog.search("L",id,0,5,"priceAsc");assertTrue(p.getTotalElements()>5);for(var x:p)assertTrue(x.name.toLowerCase().contains("l")&&x.category.id.equals(id));var list=p.getContent();for(int i=1;i<list.size();i++)assertTrue(list.get(i-1).price.compareTo(list.get(i).price)<=0);}
 @Test void descendingAcrossPages(){var a=catalog.search("",null,0,5,"priceDesc");var b=catalog.search("",null,1,5,"priceDesc");assertTrue(a.getContent().getLast().price.compareTo(b.getContent().getFirst().price)>=0);assertTrue(a.stream().noneMatch(x->b.stream().anyMatch(y->x.id.equals(y.id))));}
 @Test void emptySearch(){assertEquals(0,catalog.search("NO_MATCH_123",null,0,5,"name").getTotalElements());}
 @Test void rejectInvalidParameters(){assertThrows(CatalogQueryException.class,()->catalog.search("",null,-1,5,"name"));assertThrows(CatalogQueryException.class,()->catalog.search("",null,0,500,"name"));assertThrows(CatalogQueryException.class,()->catalog.search("",null,0,5,"unknown"));assertThrows(CatalogQueryException.class,()->catalog.search("",null,99,5,"name"));}
 @Test void httpRejectsInvalidSize()throws Exception{mvc.perform(get("/menu").param("size","500").with(user("manager").roles("MANAGER"))).andExpect(status().isBadRequest()).andExpect(content().string(containsString("Page size must be between 1 and 50")));}
 @Test void httpKeepsFilters()throws Exception{var id=categories.findByName("Pizza").orElseThrow().id;mvc.perform(get("/menu").param("q","L").param("categoryId",id.toString()).param("sort","priceDesc").param("size","5").with(user("manager").roles("MANAGER"))).andExpect(status().isOk()).andExpect(content().string(containsString("Showing 5 items"))).andExpect(content().string(containsString("sort=priceDesc"))).andExpect(content().string(containsString("categoryId="+id)));}
}
