package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TopPageController {
    @GetMapping("/")
    private String display(){
        return "/index.html";
    }
    @GetMapping("/userRegisterPage")
    private String register() {
    	return "userRegister.html";
    }
    @GetMapping("/logInPage")
    private String logIn() {
    	return "logIn.html";
    }
}
