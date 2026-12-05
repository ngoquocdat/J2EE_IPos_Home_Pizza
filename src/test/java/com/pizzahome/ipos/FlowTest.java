package com.pizzahome.ipos;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:ipos_test;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
@Transactional
class FlowTest {
 @Autowired OrderService service; @Autowired Orders orders; @Autowired Tables tables; @Autowired Products products; @Autowired Items items; @Autowired MockMvc mvc;
 @Test void completeDineInFlow(){
  var t=tables.findAll().getFirst();var p=products.findAll().getFirst();Long id=service.open(t.id,"waiter");
  assertTrue(tables.findById(t.id).orElseThrow().occupied);
  assertThrows(IllegalArgumentException.class,()->service.open(t.id,"other"));
  service.add(id,p.id,2,"no onion");assertEquals(0,p.price.multiply(BigDecimal.TWO).compareTo(service.total(id)));
  service.advance(id,Stage.CONFIRMED);service.advance(id,Stage.PREPARING);service.advance(id,Stage.READY);service.advance(id,Stage.SERVED);service.pay(id,Method.CASH);
  assertEquals(Stage.COMPLETED,orders.findById(id).orElseThrow().stage);assertFalse(tables.findById(t.id).orElseThrow().occupied);
  assertThrows(IllegalArgumentException.class,()->service.pay(id,Method.CASH));
 }
 @Test void emptyOrderRejected(){Long id=service.open(null,"waiter");assertThrows(IllegalArgumentException.class,()->service.advance(id,Stage.CONFIRMED));}
 @Test void invalidQuantityRejected(){Long id=service.open(null,"waiter");assertThrows(IllegalArgumentException.class,()->service.add(id,products.findAll().getFirst().id,0,""));}
 @Test void cancelReleasesTable(){var t=tables.findAll().getFirst();Long id=service.open(t.id,"waiter");service.cancel(id);assertFalse(tables.findById(t.id).orElseThrow().occupied);assertEquals(Stage.CANCELLED,orders.findById(id).orElseThrow().stage);}
 @Test void cartQuantityAndRemoval(){Long id=service.open(null,"waiter");var p=products.findAll().getFirst();service.add(id,p.id,1,"");var i=items.findByOrderIdOrderByIdAsc(id).getFirst();service.changeQuantity(id,i.id,3);assertEquals(0,p.price.multiply(BigDecimal.valueOf(3)).compareTo(service.total(id)));service.changeQuantity(id,i.id,0);assertTrue(items.findByOrderIdOrderByIdAsc(id).isEmpty());}
 @Test void anonymousRedirects()throws Exception{mvc.perform(get("/pos")).andExpect(status().is3xxRedirection());}
 @Test void waiterCannotPay()throws Exception{mvc.perform(post("/orders/1/pay").with(user("waiter").roles("WAITER")).with(csrf()).param("method","CASH")).andExpect(status().isForbidden());}
 @Test void kitchenCannotAccessMenu()throws Exception{mvc.perform(get("/menu").with(user("kitchen").roles("KITCHEN"))).andExpect(status().isForbidden());}
 @Test void csrfRequired()throws Exception{mvc.perform(post("/pos/open").with(user("waiter").roles("WAITER"))).andExpect(status().isForbidden());}
 @Test void renderCorePages()throws Exception{mvc.perform(get("/pos").with(user("waiter").roles("WAITER"))).andExpect(status().isOk());mvc.perform(get("/menu").with(user("manager").roles("MANAGER"))).andExpect(status().isOk());mvc.perform(get("/kitchen").with(user("kitchen").roles("KITCHEN"))).andExpect(status().isOk());mvc.perform(get("/reports").with(user("manager").roles("MANAGER"))).andExpect(status().isOk());mvc.perform(get("/staff").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());}
 @Test void renderOrderAndInvoice()throws Exception{Long id=service.open(null,"waiter");service.add(id,products.findAll().getFirst().id,1,"");mvc.perform(get("/orders/"+id).with(user("waiter").roles("WAITER"))).andExpect(status().isOk());for(Stage s:List.of(Stage.CONFIRMED,Stage.PREPARING,Stage.READY,Stage.SERVED))service.advance(id,s);service.pay(id,Method.TRANSFER);mvc.perform(get("/orders/"+id+"/invoice").with(user("cashier").roles("CASHIER"))).andExpect(status().isOk());}
}
