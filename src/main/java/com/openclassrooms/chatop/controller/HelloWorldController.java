package com.openclassrooms.chatop.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.chatop.service.HelloWorldService;

@RestController
public class HelloWorldController {

    @Autowired
    private HelloWorldService helloWorldService;


    @GetMapping("/hello")
    public String hello() {
        return helloWorldService.sayHello();
    }
    
}
