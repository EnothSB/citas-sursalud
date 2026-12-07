/*
 * Datos de una cita con el nombre del paciente y del médico.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.politecnico.citas.modelo.Cita;
import com.politecnico.citas.modelo.EstadoCita;
import java.time.LocalDate;
import java.time.LocalTime;

public record CitaRespuesta(Long id, LocalDate fecha, @JsonFormat(pattern = "HH:mm") LocalTime hora, EstadoCita estado,
        Long pacienteId, String paciente, String documentoPaciente,
        Long medicoId, String medico, String especialidad, String consultorio) {

    public static CitaRespuesta desde(Cita c) {
        return new CitaRespuesta(c.getId(), c.getFecha(), c.getHora(), c.getEstado(),
                c.getPaciente().getId(), c.getPaciente().getNombre(), c.getPaciente().getDocumento(),
                c.getMedico().getId(), c.getMedico().getNombre(), c.getMedico().getEspecialidad(),
                c.getMedico().getConsultorio());
    }
}
