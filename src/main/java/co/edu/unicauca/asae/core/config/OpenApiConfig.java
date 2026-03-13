package co.edu.unicauca.asae.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;


@Configuration
public class OpenApiConfig {



    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("API REST")
                        .version("1.2")
                        .description("TEMPLATE API REST")  );
                
                // // Requiere autenticación por defecto
                // .addSecurityItem(new SecurityRequirement()
                //         .addList(SECURITY_SCHEME_NAME))

                // // Define esquema JWT
                // .components(new Components()
                //         .addSecuritySchemes(SECURITY_SCHEME_NAME,
                //                 new SecurityScheme()
                //                         .name("Authorization")
                //                         .type(SecurityScheme.Type.HTTP)
                //                         .scheme("bearer")
                //                         .bearerFormat("JWT")
                //         ));
    }
}
