package com.pizzahome.ipos;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
class DemoData {
 @Bean CommandLineRunner seed(Categories c,Products p,Tables t,StaffAccounts a,PasswordEncoder e){return args->{
  if(c.count()==0){Category pizza=c.save(new Category("Pizza")), drinks=c.save(new Category("Drinks"));
   p.save(new Product("Margherita M",pizza,new BigDecimal("159000")));p.save(new Product("Pepperoni L",pizza,new BigDecimal("189000")));p.save(new Product("Seafood L",pizza,new BigDecimal("229000")));p.save(new Product("Coca Cola",drinks,new BigDecimal("25000")));
  }
  if(t.count()==0)for(int i=1;i<=8;i++)t.save(new DiningTable("Table "+i));
  for(String role:new String[]{"ADMIN","MANAGER","CASHIER","WAITER","KITCHEN"})if(a.findByUsername(role.toLowerCase()).isEmpty())a.save(new Staff(role.toLowerCase(),e.encode("Demo123!"),role));
 };}
}
