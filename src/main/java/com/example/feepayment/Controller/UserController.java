package com.example.feepayment.Controller;

import com.example.feepayment.Entity.Role;
import com.example.feepayment.Entity.User;
import com.example.feepayment.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String homePage() {
        return "index"; // home page
    }

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String registerUser(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String email,
                             @RequestParam String fullName,
                             Model model) {
        // Check if username already exists
        if (userService.getUserByUsername(username) != null) {
            model.addAttribute("error", "Username already exists!");
            return "signup";
        }

        // Create new user
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password); // Don't encode here - UserService will handle it
        newUser.setEmail(email);
        newUser.setFullName(fullName);
        newUser.setRole(Role.STUDENT); // Default role is student

        try {
            userService.registerUser(newUser);
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            model.addAttribute("error", "Error creating account: " + e.getMessage());
            return "signup";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // login.html
    }

    // Login is now handled by Spring Security

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("message", "Welcome Admin!");
        return "admin-dashboard";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(Model model, java.security.Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName());
        model.addAttribute("user", currentUser);
        return "student-dashboard";
    }

    @GetMapping("/student/profile")
    public String studentProfile(Model model, java.security.Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName());
        model.addAttribute("user", currentUser);
        return "student-profile";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logoutPost(HttpSession session) {
        // Support form POST logout from templates (uses CSRF token)
        session.invalidate();
        return "redirect:/login";
    }
}
