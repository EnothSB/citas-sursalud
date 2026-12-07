/*
 * Entidad Cita: une a un paciente con un médico en una fecha y hora.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.modelo;

import com.politecnico.citas.excepcion.ReglaNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "citas", indexes = {
        @Index(name = "ix_citas_medico_fecha", columnList = "medico_id, fecha"),
        @Index(name = "ix_citas_paciente", columnList = "paciente_id")
})
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoCita estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    protected Cita() {
    }

    public Cita(Paciente paciente, Medico medico, LocalDate fecha, LocalTime hora) {
        this.paciente = paciente;
        this.medico = medico;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = EstadoCita.PROGRAMADA;
    }

    /** El paciente cancela: solo se puede si la cita sigue programada y todavía no ha pasado. */
    public void cancelar(LocalDateTime ahora) {
        if (estado != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se puede cancelar una cita programada; esta cita está " + estado + ".");
        }
        if (fecha.atTime(hora).isBefore(ahora)) {
            throw new ReglaNegocioException("No se puede cancelar una cita que ya pasó.");
        }
        estado = EstadoCita.CANCELADA;
    }

    /** El médico marca la cita como atendida. */
    public void atender() {
        if (estado != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Solo se puede atender una cita programada; esta cita está " + estado + ".");
        }
        estado = EstadoCita.ATENDIDA;
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public EstadoCita getEstado() { return estado; }
    public Paciente getPaciente() { return paciente; }
    public Medico getMedico() { return medico; }
}
