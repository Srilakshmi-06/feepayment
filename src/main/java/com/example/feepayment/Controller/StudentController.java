package com.example.feepayment.Controller;

import com.example.feepayment.Entity.Role;
import com.example.feepayment.Entity.User;
import com.example.feepayment.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/admin/students")
public class StudentController {

    @Autowired
    private UserService userService;



    @GetMapping
    public String listStudents(Model model) {
        List<User> students = userService.getAllUsers().stream()
                .filter(u -> u.getRole() == Role.STUDENT)
                .toList();
        model.addAttribute("students", students);
        return "student-list";
    }

    @GetMapping("/add")
    public String addStudentForm(Model model) {
        model.addAttribute("student", new User());
        return "student-form";
    }

    @PostMapping("/save")
    public String saveStudent(User student) {
        userService.registerUser(student);
        return "redirect:/admin/students";
    }
}
