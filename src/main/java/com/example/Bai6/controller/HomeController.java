package com.example.Bai6.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/home")
    public String home(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        return "home";
    }
    @GetMapping("/403")
    public String accessDenied() {
        return "403";
    }
}