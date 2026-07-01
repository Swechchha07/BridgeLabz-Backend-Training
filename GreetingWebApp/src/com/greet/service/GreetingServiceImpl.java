package com.greet.service;
import com.greet.model.Greeting;
public class GreetingServiceImpl implements GreetingService {

    private String prefix;

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public void init() {
        System.out.println("=== GreetingServiceImpl initialized ===");
        System.out.println("    Prefix set to: " + prefix);
    }

    public void destroy() {
        System.out.println("=== GreetingServiceImpl destroyed ===");
    }

    @Override
    public Greeting greet(String name) {
        String message = prefix + ", " + name + "!";
        System.out.println("    GreetingServiceImpl.greet() → " + message);
        return new Greeting(message);
    }
}