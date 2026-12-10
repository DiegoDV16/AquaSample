package cl.aquasample.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI aquasampleOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AquaSample API")
                        .version("1.0.0")
                        .description("API REST para el registro, consulta y validación de muestras de choritos de ALDEMAR SpA.")
                        .license(new License().name("Uso interno")))
                .components(new Components().addSecuritySchemes(
                        SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pega el token devuelto por POST /api/auth/login")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
    }
}
