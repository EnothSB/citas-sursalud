/*
 * Datos para solicitar una cita.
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
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CitaSolicitud(
        @Schema(example = "1") @NotNull Long pacienteId,
        @Schema(example = "1") @NotNull Long medicoId,
        @Schema(type = "string", example = "2026-12-15") @NotNull @FutureOrPresent(message = "no puede ser una fecha pasada") LocalDate fecha,
        @Schema(type = "string", example = "09:30") @JsonFormat(pattern = "HH:mm") @NotNull LocalTime hora) {
}
