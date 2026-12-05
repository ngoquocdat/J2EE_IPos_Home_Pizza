package com.pizzahome.ipos;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OrderServiceTest {
 @Test void subtotalUsesSnapshot(){Category c=new Category("Pizza");Product p=new Product("M",c,new BigDecimal("159000"));OrderItem item=new OrderItem(new SaleOrder(null,"waiter"),p,2,"");p.price=new BigDecimal("200000");assertEquals(new BigDecimal("318000"),item.getSubtotal());}
 @Test void orderStartsDraft(){assertEquals(Stage.DRAFT,new SaleOrder(null,"waiter").getStage());}
}
