/*
 * Pruebas JUnit de los estados de una cita.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.politecnico.citas.excepcion.ReglaNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CitaTest {

    private final LocalDateTime ahora = LocalDateTime.of(2026, 12, 10, 9, 0);
    private Cita cita;

    @BeforeEach
    void preparar() {
        Paciente paciente = new Paciente("Laura Gómez", "1012345678", "3104567890", "laura@correo.com");
        Medico medico = new Medico("Andrés Rojas", "Medicina general", "C-101", LocalTime.of(8, 0), LocalTime.of(12, 0));
        cita = new Cita(paciente, medico, LocalDate.of(2026, 12, 15), LocalTime.of(8, 30));
    }

    @Test
    @DisplayName("Una cita nueva queda PROGRAMADA")
    void citaNueva() {
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
    }

    @Test
    @DisplayName("Cancelar cambia el estado a CANCELADA y no se puede cancelar dos veces")
    void cancelar() {
        cita.cancelar(ahora);
        assertEquals(EstadoCita.CANCELADA, cita.getEstado());
        assertThrows(ReglaNegocioException.class, () -> cita.cancelar(ahora));
    }

    @Test
    @DisplayName("No se puede cancelar una cita que ya pasó")
    void noCancelaPasada() {
        assertThrows(ReglaNegocioException.class, () -> cita.cancelar(LocalDateTime.of(2026, 12, 16, 8, 0)));
    }

    @Test
    @DisplayName("Atender cambia el estado a ATENDIDA y luego ya no se puede cancelar")
    void atender() {
        cita.atender();
        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
        assertThrows(ReglaNegocioException.class, () -> cita.cancelar(ahora));
    }
}
