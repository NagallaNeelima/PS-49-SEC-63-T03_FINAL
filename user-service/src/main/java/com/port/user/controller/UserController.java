
package com.port.user.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    // Accessible to USER and ADMIN
    @GetMapping
    public String getUsers() {
        return "User Service is working";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Welcome to Port Logistics";
    }

    // Accessible only to ADMIN
    @GetMapping("/admin")
    public String adminDashboard() {
        return "Welcome to Admin Dashboard";
    }
}
