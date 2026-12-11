package com.openclassrooms.chatop.model;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@Qualifier("HelloWorld")
public class HelloWorld implements CommandLineRunner {
    
    //yeah, this is a bit of a hack, but it's just for demonstration purposes
    static {
        System.out.println("HelloWorld class loaded in class loader !");
    }
    //will run once the Spring context has created the bean and injected it into the Spring IoC container ?
    @Override
    public void run(String... args) throws Exception {
        System.out.println("Hello World!");
    }

    public String sayHello() {
        String message = "Hello from " + this.getClass().getSimpleName() + " class !";
        return message;  
    }
    
}
