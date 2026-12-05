package com.pizzahome.ipos;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional
public class OrderService {
 private final Orders orders; private final Tables tables; private final Products products; private final Items items;
 OrderService(Orders o,Tables t,Products p,Items i){orders=o;tables=t;products=p;items=i;}
 public Long open(Long tableId,String user){
  DiningTable t=tableId==null?null:tables.lock(tableId).orElseThrow(()->new IllegalArgumentException("Table not found"));
  if(t!=null){if(t.occupied)throw new IllegalArgumentException("Table occupied");t.occupied=true;}
  return orders.save(new SaleOrder(t,user)).id;
 }
 private SaleOrder lock(Long id){return orders.lock(id).orElseThrow(()->new IllegalArgumentException("Order not found"));}
 private void require(SaleOrder o,Stage expected){if(o.stage!=expected)throw new IllegalArgumentException("Expected "+expected+", got "+o.stage);}
 public void add(Long id,Long productId,int qty,String note){
  SaleOrder o=lock(id);require(o,Stage.DRAFT);
  if(qty<1||qty>99||note!=null&&note.length()>250)throw new IllegalArgumentException("Invalid quantity or note");
  Product p=products.findById(productId).orElseThrow(()->new IllegalArgumentException("Product not found"));
  if(!p.active)throw new IllegalArgumentException("Product unavailable");
  items.save(new OrderItem(o,p,qty,note));
 }
 public void changeQuantity(Long id,Long itemId,int qty){
  SaleOrder o=lock(id);require(o,Stage.DRAFT);
  OrderItem i=items.findById(itemId).orElseThrow(()->new IllegalArgumentException("Item not found"));
  if(!i.order.id.equals(id)||qty<0||qty>99)throw new IllegalArgumentException("Invalid item or quantity");
  if(qty==0)items.delete(i);else i.quantity=qty;
 }
 public void advance(Long id,Stage next){
  SaleOrder o=lock(id);
  Stage expected=switch(next){case CONFIRMED->Stage.DRAFT;case PREPARING->Stage.CONFIRMED;case READY->Stage.PREPARING;case SERVED->Stage.READY;default->throw new IllegalArgumentException("Invalid transition");};
  require(o,expected);
  if(next==Stage.CONFIRMED&&items.findByOrderIdOrderByIdAsc(id).isEmpty())throw new IllegalArgumentException("Empty order");
  o.stage=next;
 }
 public void pay(Long id,Method method){
  SaleOrder o=lock(id);require(o,Stage.SERVED);
  if(method==null)throw new IllegalArgumentException("Payment method required");
  BigDecimal total=total(id);
  if(total.signum()<=0)throw new IllegalArgumentException("Invalid total");
  o.paidAmount=total;o.paymentMethod=method;o.paidAt=LocalDateTime.now();o.stage=Stage.COMPLETED;release(o);
 }
 public void cancel(Long id){
  SaleOrder o=lock(id);if(o.stage!=Stage.DRAFT&&o.stage!=Stage.CONFIRMED)throw new IllegalArgumentException("Cannot cancel after preparation");
  o.stage=Stage.CANCELLED;release(o);
 }
 private void release(SaleOrder o){if(o.diningTable!=null)tables.lock(o.diningTable.id).orElseThrow().occupied=false;}
 @Transactional(readOnly=true) public BigDecimal total(Long id){return items.findByOrderIdOrderByIdAsc(id).stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO,BigDecimal::add);}
}
