package com.enbraun.assignment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/global")
public class GlobalController {
    @GetMapping("/hello-world")
    public String helloWorld() {
        return "Hello, World!";
    }
}
