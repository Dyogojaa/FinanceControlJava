
package br.com.financecontrol.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI financeControlOpenAPI() {
        final String esquemaSeguranca = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("FinanceControl API")
                        .version("1.0.0")
                        .description("API para gerenciamento financeiro pessoal."))
                .components(new Components()
                        .addSecuritySchemes(esquemaSeguranca,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement()
                        .addList(esquemaSeguranca));
    }
}
