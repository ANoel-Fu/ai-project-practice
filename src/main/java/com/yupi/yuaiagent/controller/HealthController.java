package com.yupi.yuaiagent.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping
    public String root() {
        return "Yu AI Agent API is running!";
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "ok";
    }
}
