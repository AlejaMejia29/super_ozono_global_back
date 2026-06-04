package com.superozono.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI superOzonoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Super Ozono Global API")
                        .description("Mini tienda online — PayPal Sandbox + MySQL")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Super Ozono Global")
                                .email("dev@superozono.com")));
    }
}
