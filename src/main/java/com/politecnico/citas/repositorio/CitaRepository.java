/*
 * Acceso a datos de citas: consultas con JOIN FETCH (sin cargas perezosas) y reportes agrupados en la base de datos.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.repositorio;

import com.politecnico.citas.modelo.Cita;
import com.politecnico.citas.modelo.EstadoCita;
import com.politecnico.citas.modelo.Paciente;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    @Query("""
            select c from Cita c join fetch c.paciente join fetch c.medico
            where (:fecha is null or c.fecha = :fecha) and (:estado is null or c.estado = :estado)
            order by c.fecha, c.hora""")
    List<Cita> buscar(@Param("fecha") LocalDate fecha, @Param("estado") EstadoCita estado);

    @Query("select c from Cita c join fetch c.paciente join fetch c.medico where c.id = :id")
    Optional<Cita> buscarConDetalle(@Param("id") Long id);

    @Query("""
            select c from Cita c join fetch c.paciente join fetch c.medico
            where c.paciente.id = :pacienteId order by c.fecha, c.hora""")
    List<Cita> citasDelPaciente(@Param("pacienteId") Long pacienteId);

    @Query("""
            select c from Cita c join fetch c.paciente join fetch c.medico
            where c.medico.id = :medicoId and c.fecha = :fecha and c.estado <> com.politecnico.citas.modelo.EstadoCita.CANCELADA
            order by c.hora""")
    List<Cita> agendaDelMedico(@Param("medicoId") Long medicoId, @Param("fecha") LocalDate fecha);

    @Query("""
            select c.hora from Cita c
            where c.medico.id = :medicoId and c.fecha = :fecha and c.estado <> com.politecnico.citas.modelo.EstadoCita.CANCELADA""")
    List<LocalTime> horasOcupadas(@Param("medicoId") Long medicoId, @Param("fecha") LocalDate fecha);

    @Query("""
            select distinct c.paciente from Cita c
            where c.medico.id = :medicoId and c.estado <> com.politecnico.citas.modelo.EstadoCita.CANCELADA""")
    List<Paciente> pacientesDelMedico(@Param("medicoId") Long medicoId);

    boolean existsByMedicoIdAndFechaAndHoraAndEstadoNot(Long medicoId, LocalDate fecha, LocalTime hora, EstadoCita estado);

    boolean existsByPacienteIdAndFechaAndHoraAndEstadoNot(Long pacienteId, LocalDate fecha, LocalTime hora, EstadoCita estado);

    long countByFecha(LocalDate fecha);

    @Query("select c.estado as estado, count(c) as total from Cita c group by c.estado")
    List<ConteoPorEstado> contarPorEstado();

    @Query("""
            select m.id as medicoId, m.nombre as medico, m.especialidad as especialidad, count(c) as total,
                   coalesce(sum(case when c.estado = com.politecnico.citas.modelo.EstadoCita.PROGRAMADA then 1 else 0 end), 0) as programadas,
                   coalesce(sum(case when c.estado = com.politecnico.citas.modelo.EstadoCita.ATENDIDA then 1 else 0 end), 0) as atendidas,
                   coalesce(sum(case when c.estado = com.politecnico.citas.modelo.EstadoCita.CANCELADA then 1 else 0 end), 0) as canceladas
            from Medico m left join Cita c on c.medico = m
            group by m.id, m.nombre, m.especialidad
            order by m.especialidad, m.nombre""")
    List<CitasPorMedico> contarPorMedico();

    interface ConteoPorEstado {
        EstadoCita getEstado();
        long getTotal();
    }

    interface CitasPorMedico {
        Long getMedicoId();
        String getMedico();
        String getEspecialidad();
        long getTotal();
        long getProgramadas();
        long getAtendidas();
        long getCanceladas();
    }
}
