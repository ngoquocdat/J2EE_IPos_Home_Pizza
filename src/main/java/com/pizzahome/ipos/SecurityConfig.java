package com.pizzahome.ipos;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
@Configuration
class SecurityConfig {
 @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService users(StaffAccounts accounts){return name->accounts.findByUsername(name).map(u->User.withUsername(u.username).password(u.password).roles(u.role).disabled(!u.enabled).build()).orElseThrow(()->new UsernameNotFoundException(name));}
 @Bean SecurityFilterChain security(HttpSecurity http)throws Exception{
  http.authorizeHttpRequests(a->a
   .requestMatchers("/css/**","/login","/error").permitAll()
   .requestMatchers("/staff/**").hasRole("ADMIN")
   .requestMatchers("/menu/**","/reports/**").hasAnyRole("ADMIN","MANAGER")
   .requestMatchers("/kitchen/**").hasRole("KITCHEN")
   .requestMatchers("/orders/*/pay","/orders/*/invoice").hasAnyRole("ADMIN","MANAGER","CASHIER")
   .requestMatchers("/orders/*/cancel").hasAnyRole("ADMIN","MANAGER")
   .requestMatchers("/pos/**","/orders/**").hasAnyRole("ADMIN","MANAGER","CASHIER","WAITER")
   .anyRequest().authenticated()).formLogin(f->f.loginPage("/login").defaultSuccessUrl("/",true).permitAll()).logout(l->l.logoutSuccessUrl("/login?logout"));
  return http.build();
 }
}
