package com.openclassrooms.chatop.service;

import org.springframework.stereotype.Component;

import com.openclassrooms.chatop.model.HelloWorld;

@Component
public class HelloWorldService {

    public String sayHello() {
        //yeah tight coupling, but it's just a simple example
        HelloWorld helloWorld = new HelloWorld();
        return helloWorld.sayHello();
    }
    
}
