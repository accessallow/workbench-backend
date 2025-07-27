package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public AdminController(UserRepository repo, PasswordEncoder encoder){
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "Admin Dashboard";
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    @PostMapping("/create_user")
    public User createUser(@RequestBody User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        user.setRoles(Set.of("ROLE_USER"));
        return repo.save(user);
    }

    @PostMapping("/create_admin")
    public User createAdmin(@RequestBody User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        user.setRoles(Set.of("ROLE_ADMIN"));
        return repo.save(user);
    }
}
