package com.healthcare.controller;

import com.healthcare.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("page", "login");
        return "common/login";
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("page", "home");
        return "common/home";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("page", "register");
        return "common/register";
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String name,
                                 @RequestParam(required = false) Integer age,
                                 @RequestParam(required = false) String contact,
                                 @RequestParam String email,
                                 @RequestParam String password,
                                 Model model) {
        authService.registerPatient(name, age, contact, email, password);
        model.addAttribute("message", "Registration successful. Please login.");
        model.addAttribute("page", "login");
        return "common/login";
    }

    @GetMapping("/post-login")
    public String postLogin(Authentication authentication) {
        if (authentication == null) return "redirect:/login";
        boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
        boolean isDoctor = hasRole(authentication, "ROLE_DOCTOR");
        if (isAdmin) return "redirect:/admin/dashboard";
        if (isDoctor) return "redirect:/doctor/dashboard";
        return "redirect:/patient/dashboard";
    }

    private boolean hasRole(Authentication authentication, String role) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (authority.getAuthority().equals(role)) return true;
        }
        return false;
    }
}

