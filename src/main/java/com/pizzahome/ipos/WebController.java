package com.pizzahome.ipos;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.jdbc.core.JdbcTemplate;
@Controller
class WebController {
 private final Categories categories; private final Products products; private final Tables tables; private final Orders orders; private final Items items; private final StaffAccounts staff; private final OrderService service; private final PasswordEncoder encoder; private final JdbcTemplate jdbc; private final CatalogService catalog;
 WebController(Categories c,Products p,Tables t,Orders o,Items i,StaffAccounts s,OrderService v,PasswordEncoder e,JdbcTemplate j,CatalogService catalog){categories=c;products=p;tables=t;orders=o;items=i;staff=s;service=v;encoder=e;jdbc=j;this.catalog=catalog;}
 @GetMapping("/login") String login(){return "login";}
 @GetMapping("/") String home(){return "home";}
 @GetMapping("/pos") String pos(Model m){m.addAttribute("tables",tables.findAll(Sort.by("id")));m.addAttribute("orders",orders.findAllByOrderByCreatedAtDesc());return "pos";}
 @PostMapping("/pos/open") String open(@RequestParam(required=false) Long tableId,Principal p){return "redirect:/orders/"+service.open(tableId,p.getName());}
 @GetMapping("/orders/{id}") String order(@PathVariable Long id,@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int page,Model m){
  details(id,m);m.addAttribute("products",products.findByActiveTrueAndNameContainingIgnoreCase(q,PageRequest.of(Math.max(0,page),12,Sort.by("name"))));m.addAttribute("q",q);return "order";
 }
 private void details(Long id,Model m){m.addAttribute("order",orders.findById(id).orElseThrow(()->new IllegalArgumentException("Order not found")));m.addAttribute("items",items.findByOrderIdOrderByIdAsc(id));m.addAttribute("total",service.total(id));}
 @PostMapping("/orders/{id}/add") String add(@PathVariable Long id,@RequestParam Long productId,@RequestParam int qty,@RequestParam(defaultValue="") String note){service.add(id,productId,qty,note);return "redirect:/orders/"+id;}
 @PostMapping("/orders/{id}/quantity") String quantity(@PathVariable Long id,@RequestParam Long itemId,@RequestParam int qty){service.changeQuantity(id,itemId,qty);return "redirect:/orders/"+id;}
 @PostMapping("/orders/{id}/confirm") String confirm(@PathVariable Long id){service.advance(id,Stage.CONFIRMED);return "redirect:/orders/"+id;}
 @PostMapping("/orders/{id}/serve") String serve(@PathVariable Long id){service.advance(id,Stage.SERVED);return "redirect:/orders/"+id;}
 @PostMapping("/orders/{id}/cancel") String cancel(@PathVariable Long id){service.cancel(id);return "redirect:/pos";}
 @PostMapping("/orders/{id}/pay") String pay(@PathVariable Long id,@RequestParam Method method){service.pay(id,method);return "redirect:/orders/"+id+"/invoice";}
 @GetMapping("/orders/{id}/invoice") String invoice(@PathVariable Long id,Model m){if(orders.findById(id).orElseThrow().stage!=Stage.COMPLETED)throw new IllegalArgumentException("Order not paid");details(id,m);return "invoice";}
 @GetMapping("/kitchen") String kitchen(Model m){var list=orders.findByStageInOrderByCreatedAtAsc(List.of(Stage.CONFIRMED,Stage.PREPARING));m.addAttribute("orders",list);Map<Long,List<OrderItem>> lines=new HashMap<>();for(var o:list)lines.put(o.id,items.findByOrderIdOrderByIdAsc(o.id));m.addAttribute("lines",lines);return "kitchen";}
 @PostMapping("/kitchen/{id}/start") String start(@PathVariable Long id){service.advance(id,Stage.PREPARING);return "redirect:/kitchen";}
 @PostMapping("/kitchen/{id}/ready") String ready(@PathVariable Long id){service.advance(id,Stage.READY);return "redirect:/kitchen";}
 record ProductForm(@NotBlank @Size(max=120) String name,@NotNull Long categoryId,@NotNull @DecimalMin("1") @Digits(integer=12,fraction=0) BigDecimal price){}
 @GetMapping("/menu") String menu(@RequestParam(defaultValue="") String q,@RequestParam(required=false) Long categoryId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="5") int size,@RequestParam(defaultValue="name") String sort,Model m){
  var result=catalog.search(q,categoryId,page,size,sort);
  m.addAttribute("products",result);m.addAttribute("categories",categories.findAll());
  m.addAttribute("q",q);m.addAttribute("categoryId",categoryId);m.addAttribute("sort",sort);m.addAttribute("size",size);
  return "menu";
 }
 @ExceptionHandler(CatalogQueryException.class)
 @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST)
 String invalidCatalog(CatalogQueryException e,Model m){m.addAttribute("message",e.getMessage());return "problem";}
 @PostMapping("/menu/category") String category(@RequestParam String name){if(name.isBlank()||name.length()>80||categories.findByName(name.trim()).isPresent())throw new IllegalArgumentException("Invalid or duplicate category");categories.save(new Category(name.trim()));return "redirect:/menu";}
 @PostMapping("/menu/product") String product(@RequestParam(required=false) Long id,@Valid @ModelAttribute ProductForm form,BindingResult errors){
  if(errors.hasErrors())throw new IllegalArgumentException("Invalid product name, category or price");
  Category c=categories.findById(form.categoryId()).orElseThrow();Product p=id==null?new Product(form.name().trim(),c,form.price()):products.findById(id).orElseThrow();p.name=form.name().trim();p.category=c;p.price=form.price();products.save(p);return "redirect:/menu";}
 @PostMapping("/menu/{id}/toggle") String toggle(@PathVariable Long id){Product p=products.findById(id).orElseThrow();p.active=!p.active;products.save(p);return "redirect:/menu";}
 @GetMapping("/staff") String staff(Model m){m.addAttribute("staff",staff.findAll());return "staff";}
 @PostMapping("/staff") String createStaff(@RequestParam String username,@RequestParam String password,@RequestParam String role){if(!username.matches("[a-zA-Z0-9_]{3,30}")||password.length()<8||password.length()>64||!List.of("ADMIN","MANAGER","CASHIER","WAITER","KITCHEN").contains(role)||staff.findByUsername(username).isPresent())throw new IllegalArgumentException("Invalid staff details");staff.save(new Staff(username,encoder.encode(password),role));return "redirect:/staff";}
 @PostMapping("/staff/{id}/toggle") String toggleStaff(@PathVariable Long id,Principal principal){Staff u=staff.findById(id).orElseThrow();if(u.username.equals(principal.getName())||u.role.equals("ADMIN"))throw new IllegalArgumentException("Cannot disable admin or self");u.enabled=!u.enabled;staff.save(u);return "redirect:/staff";}
 @GetMapping("/reports") String reports(@RequestParam(required=false) LocalDate from,@RequestParam(required=false) LocalDate to,Model m){
  if(from==null)from=LocalDate.now().withDayOfMonth(1);if(to==null)to=LocalDate.now();if(to.isBefore(from))throw new IllegalArgumentException("Invalid dates");
  var a=from.atStartOfDay();var b=to.plusDays(1).atStartOfDay();
  m.addAttribute("summary",jdbc.queryForMap("select count(*) as orders_count, coalesce(sum(paid_amount),0) as revenue from sales_orders where stage='COMPLETED' and paid_at>=? and paid_at<?",a,b));
  m.addAttribute("best",jdbc.queryForList("select i.product_name, sum(i.quantity) as units, sum(i.quantity*i.unit_price) as revenue from order_items i join sales_orders o on o.id=i.order_id where o.stage='COMPLETED' and o.paid_at>=? and o.paid_at<? group by i.product_name order by units desc",a,b));m.addAttribute("from",from);m.addAttribute("to",to);return "reports";
 }
 @ExceptionHandler({IllegalArgumentException.class,NoSuchElementException.class,org.springframework.dao.DataIntegrityViolationException.class})
 String invalid(Exception e,Model m){m.addAttribute("message",e instanceof IllegalArgumentException?e.getMessage():"Record unavailable or duplicate data");return "problem";}
}
