/*
 * Pruebas JUnit de las reglas del horario del médico.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.politecnico.citas.excepcion.ReglaNegocioException;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MedicoTest {

    private final Medico medico = new Medico("Andrés Rojas", "Medicina general", "C-101", LocalTime.of(8, 0), LocalTime.of(10, 0));

    @Test
    @DisplayName("Una jornada de 8:00 a 10:00 tiene 4 franjas de 30 minutos")
    void franjasDeLaJornada() {
        assertEquals(4, medico.franjas().size());
        assertEquals(LocalTime.of(8, 0), medico.franjas().getFirst());
        assertEquals(LocalTime.of(9, 30), medico.franjas().getLast());
    }

    @Test
    @DisplayName("Solo atiende al inicio de una franja dentro de su jornada")
    void atiendeSoloEnFranjas() {
        assertTrue(medico.atiendeA(LocalTime.of(8, 30)));
        assertFalse(medico.atiendeA(LocalTime.of(8, 15)));
        assertFalse(medico.atiendeA(LocalTime.of(10, 0)));
        assertFalse(medico.atiendeA(LocalTime.of(7, 30)));
    }

    @Test
    @DisplayName("Cambiar el horario cambia la disponibilidad")
    void cambiarHorario() {
        medico.cambiarHorario(LocalTime.of(14, 0), LocalTime.of(15, 0));
        assertEquals(2, medico.franjas().size());
        assertTrue(medico.atiendeA(LocalTime.of(14, 30)));
        assertFalse(medico.atiendeA(LocalTime.of(8, 0)));
    }

    @Test
    @DisplayName("No acepta un horario con la hora de fin antes del inicio")
    void horarioInvalido() {
        assertThrows(ReglaNegocioException.class, () -> medico.cambiarHorario(LocalTime.of(12, 0), LocalTime.of(9, 0)));
        assertThrows(ReglaNegocioException.class, () -> medico.cambiarHorario(LocalTime.of(9, 0), LocalTime.of(9, 15)));
    }
}
