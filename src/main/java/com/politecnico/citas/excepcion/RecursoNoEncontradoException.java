/*
 * Se lanza cuando no existe el paciente, médico o cita pedido (HTTP 404).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.excepcion;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super("No existe " + recurso + " con id " + id + ".");
    }
}
