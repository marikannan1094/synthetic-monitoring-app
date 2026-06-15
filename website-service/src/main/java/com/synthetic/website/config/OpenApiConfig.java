package com.synthetic.website.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Website Registry Microservice API")
                        .version("1.0.0")
                        .description("REST API specifications for website CRUD configurations and status toggles.")
                        .contact(new Contact()
                                .name("SRE Platform Engineers")
                                .email("sre-devops-team@example.com")));
    }
}
