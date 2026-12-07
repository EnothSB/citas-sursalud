/*
 * Franjas libres de un médico en una fecha.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadRespuesta(Long medicoId, String medico, String especialidad, LocalDate fecha,
        List<String> horasLibres) {
}
