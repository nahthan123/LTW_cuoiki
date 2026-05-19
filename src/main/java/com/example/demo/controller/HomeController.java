package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/dashboard"})
    public String home() {
        return "redirect:/adminlte/index.html";
    }

    @GetMapping("/students")
    public String students() {
        return "redirect:/adminlte/index.html#students";
    }

    @GetMapping("/student-classes")
    public String studentClasses() {
        return "redirect:/adminlte/index.html#student-classes";
    }

    @GetMapping("/student-class-sections")
    public String studentClassSections() {
        return "redirect:/adminlte/index.html#student-class-sections";
    }

    @GetMapping("/advisor-class-sections")
    public String advisorClassSections() {
        return "redirect:/adminlte/index.html#advisor-class-sections";
    }

    @GetMapping("/student-status")
    public String studentStatus() {
        return "redirect:/adminlte/index.html#student-status";
    }
}
