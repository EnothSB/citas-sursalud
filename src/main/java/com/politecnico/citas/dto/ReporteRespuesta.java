/*
 * Reporte para la administración: totales, citas por estado y por médico.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import com.politecnico.citas.modelo.EstadoCita;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReporteRespuesta(LocalDate fecha, long pacientes, long medicos, long citas, long citasDeHoy,
        Map<EstadoCita, Long> citasPorEstado, List<FilaMedico> citasPorMedico) {

    public record FilaMedico(Long medicoId, String medico, String especialidad, long total, long programadas,
            long atendidas, long canceladas) {
    }
}
