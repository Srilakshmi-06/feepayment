package com.example.feepayment.Controller;

import com.example.feepayment.Entity.User;
import com.example.feepayment.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PasswordUtilController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/encode-passwords")
    public String encodeExistingPasswords() {
        List<User> users = userRepository.findAll();
        int updated = 0;
        
        for (User user : users) {
            // Check if password is already encoded (BCrypt hashes start with $2a$, $2b$, or $2y$)
            if (!user.getPassword().startsWith("$2")) {
                String encodedPassword = passwordEncoder.encode(user.getPassword());
                user.setPassword(encodedPassword);
                userRepository.save(user);
                updated++;
            }
        }
        
        return "Updated " + updated + " user passwords to BCrypt encoding";
    }

    @GetMapping("/create-admin")
    public String createAdmin() {
        // Check if admin already exists
        if (userRepository.findByUsername("admin").isPresent()) {
            return "Admin user already exists! Username: admin<br><a href='/login'>Login here</a>";
        }
        
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("admin123"); // Don't encode here - let UserService handle it
        admin.setEmail("admin@feepayment.com");
        admin.setFullName("System Administrator");
        admin.setRole(com.example.feepayment.Entity.Role.ADMIN);
        
        // Use UserService to save (it handles password encoding)
        User savedAdmin = userRepository.save(admin);
        
        return "Admin user created successfully!<br>" +
               "Username: admin<br>" +
               "Password: admin123<br>" +
               "Role: " + savedAdmin.getRole() + "<br>" +
               "<a href='/login'>Login here</a>";
    }
    
    @GetMapping("/reset-admin")
    public String resetAdmin() {
        // Delete existing admin and create new one
        userRepository.findByUsername("admin").ifPresent(userRepository::delete);
        
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@feepayment.com");
        admin.setFullName("System Administrator");
        admin.setRole(com.example.feepayment.Entity.Role.ADMIN);
        
        userRepository.save(admin);
        
        return "Admin user reset successfully!<br>Username: admin<br>Password: admin123<br><a href='/login'>Login here</a>";
    }
}