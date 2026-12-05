package com.pizzahome.ipos;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class StaffController {

    private final StaffAccounts staff;
    private final StaffService staffService;

    StaffController(StaffAccounts staff, StaffService staffService) {
        this.staff = staff;
        this.staffService = staffService;
    }

    @GetMapping("/staff")
    String staff(Model model) {
        model.addAttribute("staff", staff.findAll());
        return "staff";
    }

    @PostMapping("/staff")
    String createStaff(@RequestParam String username,
                       @RequestParam String password, @RequestParam String role) {
        staffService.create(username, password, role);
        return "redirect:/staff";
    }

    @PostMapping("/staff/{id}/toggle")
    String toggleStaff(@PathVariable Long id, Principal principal) {
        staffService.toggle(id, principal.getName());
        return "redirect:/staff";
    }
}
