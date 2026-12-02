package com.grupo3.tp_hito_2.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API REST - Festivales")
                        .version("1.0")
                        .description("Documentación de los endpoints del Hito 3")
                        .contact(new Contact().name("Grupo 3")));
    }
}