/*
 * Datos de un paciente que devuelve la API.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.dto;

import com.politecnico.citas.modelo.Paciente;

public record PacienteRespuesta(Long id, String nombre, String documento, String telefono, String correo) {

    public static PacienteRespuesta desde(Paciente p) {
        return new PacienteRespuesta(p.getId(), p.getNombre(), p.getDocumento(), p.getTelefono(), p.getCorreo());
    }
}
