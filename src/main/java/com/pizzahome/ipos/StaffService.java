package com.pizzahome.ipos;

import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class StaffService {

    private static final Set<String> ROLES =
            Set.of("ADMIN", "MANAGER", "CASHIER", "WAITER", "KITCHEN");

    private final StaffAccounts staff;
    private final PasswordEncoder passwordEncoder;

    StaffService(StaffAccounts staff, PasswordEncoder passwordEncoder) {
        this.staff = staff;
        this.passwordEncoder = passwordEncoder;
    }

    public void create(String username, String password, String role) {
        if (!username.matches("[a-zA-Z0-9_]{3,30}")
                || password.length() < 8 || password.length() > 64
                || !ROLES.contains(role) || staff.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Invalid staff details");
        }

        staff.save(new Staff(username, passwordEncoder.encode(password), role));
    }

    public void toggle(Long id, String currentUsername) {
        Staff account = staff.findById(id).orElseThrow();
        if (account.username.equals(currentUsername) || account.role.equals("ADMIN")) {
            throw new IllegalArgumentException("Cannot disable admin or self");
        }
        account.enabled = !account.enabled;
    }
}
