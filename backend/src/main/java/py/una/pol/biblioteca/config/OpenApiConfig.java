package py.una.pol.biblioteca.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación OpenAPI. Swagger UI queda en http://localhost:8080/swagger-ui.html
 * El botón "Authorize" permite pegar el token obtenido en /api/auth/login.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Describe la API (título, versión) y declara el esquema de seguridad "bearer" (JWT),
     * para que Swagger agregue la cabecera Authorization a las pruebas.
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Biblioteca")
                        .version("1.0")
                        .description("API REST del sistema de gestión de biblioteca - Programación de Aplicaciones en Redes, FP-UNA 2026"))
                .components(new Components().addSecuritySchemes("bearer",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}
