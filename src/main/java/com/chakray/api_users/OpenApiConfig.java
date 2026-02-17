package com.chakray.api_users;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Users",
                version = "1.0",
                description = "Technical test - Users API"
        )
)
public class OpenApiConfig {}