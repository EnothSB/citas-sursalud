/*
 * Datos para registrar un médico con su horario de atención.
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;

public record MedicoSolicitud(
        @Schema(example = "Andrés Felipe Rojas") @NotBlank @Size(max = 100) String nombre,
        @Schema(example = "Medicina general") @NotBlank @Size(max = 60) String especialidad,
        @Schema(example = "C-104") @NotBlank @Size(max = 20) String consultorio,
        @Schema(type = "string", example = "08:00") @JsonFormat(pattern = "HH:mm") @NotNull LocalTime horaInicio,
        @Schema(type = "string", example = "12:00") @JsonFormat(pattern = "HH:mm") @NotNull LocalTime horaFin) {
}
