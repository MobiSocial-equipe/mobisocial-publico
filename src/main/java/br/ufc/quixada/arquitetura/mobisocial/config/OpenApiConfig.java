package br.ufc.quixada.arquitetura.mobisocial.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração do versionamento nativo de API (Spring Boot 4) e da documentação OpenAPI/Swagger.
 */
@Configuration
public class OpenApiConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer
                .usePathSegment(1, path -> path.value().startsWith("/api/"))
                .addSupportedVersions("1.0")
                .setVersionRequired(false);
    }

    @Bean
    public OpenAPI mobiSocialOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MobiSocial API")
                        .version("v1.0")
                        .description("Plataforma de Transporte e Mobilidade Urbana Inclusiva (SOA + Event-Driven, UFC Quixadá — Equipe 10)."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT obtido via POST /api/v1/auth/login")));
    }
}
