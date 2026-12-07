/*
 * Configuración: reloj en hora de Colombia y datos de la documentación Swagger/OpenAPI.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionGeneral {

    @Bean
    public Clock reloj() {
        return Clock.system(ZoneId.of("America/Bogota"));
    }

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("API de citas médicas - Clínica Sur Salud")
                .version("1.0.0")
                .description("Pacientes, médicos, citas y reportes. Caso de estudio de Lenguajes de programación "
                        + "para aplicaciones de nube - Enoth Salcedo Blandon - Politécnico Internacional."));
    }
}
