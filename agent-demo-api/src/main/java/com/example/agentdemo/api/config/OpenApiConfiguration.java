package com.example.agentdemo.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Basic OpenAPI metadata so the demo looks complete when opened from Swagger UI.
 */
@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI agentDemoOpenApi() {
        return new OpenAPI().info(new Info()
                .title("LangChain4j Agent Demo")
                .description("一个适合 Java 后端工程师学习 LangChain4j 的研发知识助手 Demo")
                .version("1.0.0-SNAPSHOT")
                .contact(new Contact().name("Codex Demo Project"))
                .license(new License().name("MIT")));
    }
}
