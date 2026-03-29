package com.example.agentdemo.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * API bootstrap class.
 * {@link ConfigurationPropertiesScan} lets us keep configuration objects in the common module without extra boilerplate.
 */
@SpringBootApplication(scanBasePackages = "com.example.agentdemo")
@ConfigurationPropertiesScan(basePackages = "com.example.agentdemo")
public class AgentDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentDemoApplication.class, args);
    }
}
