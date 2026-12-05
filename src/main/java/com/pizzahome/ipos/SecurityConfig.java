package com.pizzahome.ipos;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {

    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(StaffAccounts accounts) {
        return username -> accounts.findByUsername(username)
                .map(account -> User.withUsername(account.username)
                        .password(account.password)
                        .roles(account.role)
                        .disabled(!account.enabled)
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/login", "/error").permitAll()
                .requestMatchers("/staff/**").hasRole("ADMIN")
                .requestMatchers("/menu/**", "/reports/**").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/kitchen/**").hasRole("KITCHEN")
                .requestMatchers("/orders/*/pay", "/orders/*/invoice")
                    .hasAnyRole("ADMIN", "MANAGER", "CASHIER")
                .requestMatchers("/orders/*/cancel").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/pos/**", "/orders/**")
                    .hasAnyRole("ADMIN", "MANAGER", "CASHIER", "WAITER")
                .anyRequest().authenticated())
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));

        return http.build();
    }
}
