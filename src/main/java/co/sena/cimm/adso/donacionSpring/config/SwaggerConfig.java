package co.sena.cimm.adso.donacionSpring.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Sistema de Donación de Sangre")
                        .description("API REST para gestionar el proceso de donación de sangre — SENA CIMM ADSO")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("SENA CIMM")
                                .email("adso@sena.edu.co")))
                .tags(List.of(
                        new Tag().name("Donantes").description("Registro y gestión de donantes"),
                        new Tag().name("Donaciones").description("Registro de donaciones y historial"),
                        new Tag().name("Consentimientos").description("Firma de consentimiento informado"),
                        new Tag().name("Inventario").description("Control de disponibilidad de sangre por tipo")));
    }
}
