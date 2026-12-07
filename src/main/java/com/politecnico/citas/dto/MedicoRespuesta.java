/*
 * Datos de un médico que devuelve la API.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.politecnico.citas.modelo.Medico;
import java.time.LocalTime;

public record MedicoRespuesta(Long id, String nombre, String especialidad, String consultorio,
        @JsonFormat(pattern = "HH:mm") LocalTime horaInicio, @JsonFormat(pattern = "HH:mm") LocalTime horaFin) {

    public static MedicoRespuesta desde(Medico m) {
        return new MedicoRespuesta(m.getId(), m.getNombre(), m.getEspecialidad(), m.getConsultorio(),
                m.getHoraInicio(), m.getHoraFin());
    }
}
