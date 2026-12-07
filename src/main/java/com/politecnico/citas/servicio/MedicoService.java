/*
 * Reglas del negocio de los médicos: agenda, pacientes y disponibilidad.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.servicio;

import com.politecnico.citas.dto.CitaRespuesta;
import com.politecnico.citas.dto.DisponibilidadRespuesta;
import com.politecnico.citas.dto.HorarioSolicitud;
import com.politecnico.citas.dto.MedicoRespuesta;
import com.politecnico.citas.dto.MedicoSolicitud;
import com.politecnico.citas.dto.PacienteRespuesta;
import com.politecnico.citas.excepcion.RecursoNoEncontradoException;
import com.politecnico.citas.modelo.Medico;
import com.politecnico.citas.repositorio.CitaRepository;
import com.politecnico.citas.repositorio.MedicoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicoService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final MedicoRepository medicos;
    private final CitaRepository citas;
    private final Clock reloj;

    public MedicoService(MedicoRepository medicos, CitaRepository citas, Clock reloj) {
        this.medicos = medicos;
        this.citas = citas;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<MedicoRespuesta> listar(String especialidad) {
        List<Medico> lista = (especialidad == null || especialidad.isBlank())
                ? medicos.findAllByOrderByEspecialidadAscNombreAsc()
                : medicos.findByEspecialidadIgnoreCaseOrderByNombreAsc(especialidad.trim());
        return lista.stream().map(MedicoRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public MedicoRespuesta obtener(Long id) {
        return MedicoRespuesta.desde(buscar(id));
    }

    @Transactional
    public MedicoRespuesta registrar(MedicoSolicitud datos) {
        Medico nuevo = new Medico(datos.nombre().trim(), datos.especialidad().trim(), datos.consultorio().trim(),
                datos.horaInicio(), datos.horaFin());
        return MedicoRespuesta.desde(medicos.save(nuevo));
    }

    /** El médico administra su disponibilidad cambiando su horario de atención. */
    @Transactional
    public MedicoRespuesta cambiarHorario(Long id, HorarioSolicitud horario) {
        Medico medico = buscar(id);
        medico.cambiarHorario(horario.horaInicio(), horario.horaFin());
        return MedicoRespuesta.desde(medico);
    }

    /** Agenda del médico en una fecha (citas programadas y atendidas). */
    @Transactional(readOnly = true)
    public List<CitaRespuesta> agenda(Long id, LocalDate fecha) {
        buscar(id);
        return citas.agendaDelMedico(id, fecha).stream().map(CitaRespuesta::desde).toList();
    }

    /** Pacientes que tienen o tuvieron cita con el médico. */
    @Transactional(readOnly = true)
    public List<PacienteRespuesta> pacientes(Long id) {
        buscar(id);
        return citas.pacientesDelMedico(id).stream()
                .sorted(Comparator.comparing(p -> p.getNombre()))
                .map(PacienteRespuesta::desde).toList();
    }

    /** Franjas libres del médico en una fecha: su jornada menos las horas ocupadas y las que ya pasaron. */
    @Transactional(readOnly = true)
    public DisponibilidadRespuesta disponibilidad(Long id, LocalDate fecha) {
        Medico medico = buscar(id);
        Set<LocalTime> ocupadas = new HashSet<>(citas.horasOcupadas(id, fecha));
        LocalDate hoy = LocalDate.now(reloj);
        LocalTime ahora = LocalTime.now(reloj);
        List<String> libres = fecha.isBefore(hoy) ? List.of() : medico.franjas().stream()
                .filter(hora -> !ocupadas.contains(hora))
                .filter(hora -> !fecha.equals(hoy) || hora.isAfter(ahora))
                .map(hora -> hora.format(HH_MM))
                .toList();
        return new DisponibilidadRespuesta(medico.getId(), medico.getNombre(), medico.getEspecialidad(), fecha, libres);
    }

    Medico buscar(Long id) {
        return medicos.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("un médico", id));
    }
}
