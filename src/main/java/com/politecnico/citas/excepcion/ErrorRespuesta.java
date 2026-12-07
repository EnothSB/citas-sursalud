/*
 * Cuerpo JSON de las respuestas de error de la API.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.excepcion;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorRespuesta(int estado, String error, String mensaje, List<String> detalles, LocalDateTime fecha) {
}
