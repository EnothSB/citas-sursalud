/*
 * Entidad Medico: profesional con especialidad, consultorio y horario de atención (su disponibilidad).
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
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medicos")
public class Medico {

    /** Cada cita ocupa una franja de 30 minutos. */
    public static final int MINUTOS_POR_CITA = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String especialidad;

    @Column(nullable = false, length = 20)
    private String consultorio;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    protected Medico() {
    }

    public Medico(String nombre, String especialidad, String consultorio, LocalTime horaInicio, LocalTime horaFin) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.consultorio = consultorio;
        cambiarHorario(horaInicio, horaFin);
    }

    /** El médico administra su disponibilidad cambiando la jornada en la que atiende. */
    public void cambiarHorario(LocalTime inicio, LocalTime fin) {
        if (inicio == null || fin == null || !inicio.isBefore(fin)) {
            throw new ReglaNegocioException("La hora de inicio debe ser anterior a la hora de fin.");
        }
        if (Duration.between(inicio, fin).toMinutes() < MINUTOS_POR_CITA) {
            throw new ReglaNegocioException("La jornada debe durar al menos " + MINUTOS_POR_CITA + " minutos.");
        }
        this.horaInicio = inicio;
        this.horaFin = fin;
    }

    /** Todas las franjas de la jornada: 08:00, 08:30, 09:00... */
    public List<LocalTime> franjas() {
        long cantidad = Duration.between(horaInicio, horaFin).toMinutes() / MINUTOS_POR_CITA;
        List<LocalTime> franjas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            franjas.add(horaInicio.plusMinutes((long) i * MINUTOS_POR_CITA));
        }
        return franjas;
    }

    /** Una cita solo puede empezar al inicio de una franja de la jornada. */
    public boolean atiendeA(LocalTime hora) {
        return franjas().contains(hora);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public String getConsultorio() { return consultorio; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
}
