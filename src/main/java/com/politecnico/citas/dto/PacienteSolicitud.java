/*
 * Datos para registrar un paciente (validados con Bean Validation).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PacienteSolicitud(
        @Schema(example = "Laura Gómez Rincón") @NotBlank @Size(max = 100) String nombre,
        @Schema(example = "1012345678") @NotBlank @Pattern(regexp = "\\d{5,12}", message = "debe tener entre 5 y 12 dígitos") String documento,
        @Schema(example = "3104567890") @NotBlank @Pattern(regexp = "\\d{7,10}", message = "debe tener entre 7 y 10 dígitos") String telefono,
        @Schema(example = "laura.gomez@correo.com") @NotBlank @Email @Size(max = 120) String correo) {
}
