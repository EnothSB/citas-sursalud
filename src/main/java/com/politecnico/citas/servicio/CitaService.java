/*
 * Reglas del negocio de las citas: agendar sin duplicados, cancelar y atender.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.servicio;

import com.politecnico.citas.dto.CitaRespuesta;
import com.politecnico.citas.dto.CitaSolicitud;
import com.politecnico.citas.excepcion.RecursoNoEncontradoException;
import com.politecnico.citas.excepcion.ReglaNegocioException;
import com.politecnico.citas.modelo.Cita;
import com.politecnico.citas.modelo.EstadoCita;
import com.politecnico.citas.modelo.Medico;
import com.politecnico.citas.modelo.Paciente;
import com.politecnico.citas.repositorio.CitaRepository;
import com.politecnico.citas.repositorio.MedicoRepository;
import com.politecnico.citas.repositorio.PacienteRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CitaService {

    private final CitaRepository citas;
    private final PacienteRepository pacientes;
    private final MedicoRepository medicos;
    private final Clock reloj;

    public CitaService(CitaRepository citas, PacienteRepository pacientes, MedicoRepository medicos, Clock reloj) {
        this.citas = citas;
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<CitaRespuesta> listar(LocalDate fecha, EstadoCita estado) {
        return citas.buscar(fecha, estado).stream().map(CitaRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public CitaRespuesta obtener(Long id) {
        return CitaRespuesta.desde(buscar(id));
    }

    @Transactional
    public CitaRespuesta solicitar(CitaSolicitud datos) {
        Paciente paciente = pacientes.findById(datos.pacienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("un paciente", datos.pacienteId()));
        Medico medico = medicos.bloquearPorId(datos.medicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("un médico", datos.medicoId()));

        if (datos.fecha().atTime(datos.hora()).isBefore(LocalDateTime.now(reloj))) {
            throw new ReglaNegocioException("No se puede pedir una cita para una fecha u hora que ya pasó.");
        }
        if (!medico.atiendeA(datos.hora())) {
            throw new ReglaNegocioException("El médico " + medico.getNombre() + " atiende de " + medico.getHoraInicio()
                    + " a " + medico.getHoraFin() + " en franjas de " + Medico.MINUTOS_POR_CITA + " minutos.");
        }
        if (citas.existsByMedicoIdAndFechaAndHoraAndEstadoNot(medico.getId(), datos.fecha(), datos.hora(), EstadoCita.CANCELADA)) {
            throw new ReglaNegocioException("El médico ya tiene una cita el " + datos.fecha() + " a las " + datos.hora() + ".");
        }
        if (citas.existsByPacienteIdAndFechaAndHoraAndEstadoNot(paciente.getId(), datos.fecha(), datos.hora(), EstadoCita.CANCELADA)) {
            throw new ReglaNegocioException("El paciente ya tiene otra cita el " + datos.fecha() + " a las " + datos.hora() + ".");
        }
        return CitaRespuesta.desde(citas.save(new Cita(paciente, medico, datos.fecha(), datos.hora())));
    }

    /** Cancelar no borra la cita: cambia su estado, así queda el historial y la franja se libera. */
    @Transactional
    public CitaRespuesta cancelar(Long id) {
        Cita cita = buscar(id);
        cita.cancelar(LocalDateTime.now(reloj));
        return CitaRespuesta.desde(cita);
    }

    @Transactional
    public CitaRespuesta atender(Long id) {
        Cita cita = buscar(id);
        cita.atender();
        return CitaRespuesta.desde(cita);
    }

    private Cita buscar(Long id) {
        return citas.buscarConDetalle(id).orElseThrow(() -> new RecursoNoEncontradoException("una cita", id));
    }
}
