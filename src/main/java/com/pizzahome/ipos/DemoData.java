package com.pizzahome.ipos;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
class DemoData {
 @Bean CommandLineRunner seed(Categories c,Products p,Tables t,StaffAccounts a,PasswordEncoder e){return args->{
  if(p.count()<=4){
   Category pizza=c.findByName("Pizza").orElseGet(()->c.save(new Category("Pizza")));
   Category drinks=c.findByName("Drinks").orElseGet(()->c.save(new Category("Drinks")));
   Category sides=c.findByName("Sides").orElseGet(()->c.save(new Category("Sides")));
   var names=p.findAll().stream().map(Product::getName).collect(java.util.stream.Collectors.toSet());
   String[] pizzas={"Margherita M","Pepperoni L","Seafood L","Hawaiian M","Four Cheese M","BBQ Chicken M","Vegetarian M","Beef M","Mushroom M","Sausage M","Spicy Salami L","Truffle M","Pesto Chicken L","Tuna L","Bacon L","Garlic Chicken L","Supreme L","Spinach Feta M","Burrata L","Meat Lovers L"};
   int[] prices={159000,189000,229000,149000,169000,179000,139000,199000,129000,159000,209000,249000,219000,189000,199000,209000,239000,149000,259000,269000};
   for(int i=0;i<pizzas.length;i++) if(names.add(pizzas[i]))p.save(new Product(pizzas[i],pizza,BigDecimal.valueOf(prices[i])));
   String[] extras={"Coca Cola","Sprite","Orange Juice","Lemon Tea","Mineral Water","Garlic Bread","French Fries","Chicken Wings","Caesar Salad","Mozzarella Sticks"};
   int[] extraPrices={25000,25000,45000,35000,15000,59000,49000,89000,79000,69000};
   for(int i=0;i<extras.length;i++)if(names.add(extras[i]))p.save(new Product(extras[i],i<5?drinks:sides,BigDecimal.valueOf(extraPrices[i])));
  }
  if(t.count()==0)for(int i=1;i<=8;i++)t.save(new DiningTable("Table "+i));
  for(String role:new String[]{"ADMIN","MANAGER","CASHIER","WAITER","KITCHEN"})if(a.findByUsername(role.toLowerCase()).isEmpty())a.save(new Staff(role.toLowerCase(),e.encode("Demo123!"),role));
 };}
}
