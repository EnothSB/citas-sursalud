/*
 * Nuevo horario de atención de un médico (administrar disponibilidad).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record HorarioSolicitud(
        @Schema(type = "string", example = "14:00") @JsonFormat(pattern = "HH:mm") @NotNull LocalTime horaInicio,
        @Schema(type = "string", example = "18:00") @JsonFormat(pattern = "HH:mm") @NotNull LocalTime horaFin) {
}
