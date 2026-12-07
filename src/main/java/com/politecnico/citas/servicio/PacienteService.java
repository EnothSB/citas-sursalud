/*
 * Reglas del negocio de los pacientes.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.servicio;

import com.politecnico.citas.dto.CitaRespuesta;
import com.politecnico.citas.dto.PacienteRespuesta;
import com.politecnico.citas.dto.PacienteSolicitud;
import com.politecnico.citas.excepcion.RecursoNoEncontradoException;
import com.politecnico.citas.excepcion.ReglaNegocioException;
import com.politecnico.citas.modelo.Paciente;
import com.politecnico.citas.repositorio.CitaRepository;
import com.politecnico.citas.repositorio.PacienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PacienteService {

    private final PacienteRepository pacientes;
    private final CitaRepository citas;

    public PacienteService(PacienteRepository pacientes, CitaRepository citas) {
        this.pacientes = pacientes;
        this.citas = citas;
    }

    @Transactional(readOnly = true)
    public List<PacienteRespuesta> listar() {
        return pacientes.findAllByOrderByNombreAsc().stream().map(PacienteRespuesta::desde).toList();
    }

    @Transactional(readOnly = true)
    public PacienteRespuesta obtener(Long id) {
        return PacienteRespuesta.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public PacienteRespuesta buscarPorDocumento(String documento) {
        return pacientes.findByDocumento(documento).map(PacienteRespuesta::desde)
                .orElseThrow(() -> new ReglaNegocioException("No hay un paciente registrado con el documento " + documento + "."));
    }

    @Transactional
    public PacienteRespuesta registrar(PacienteSolicitud datos) {
        if (pacientes.existsByDocumento(datos.documento())) {
            throw new ReglaNegocioException("Ya existe un paciente con el documento " + datos.documento() + ".");
        }
        Paciente nuevo = new Paciente(datos.nombre().trim(), datos.documento(), datos.telefono(),
                datos.correo().trim().toLowerCase());
        return PacienteRespuesta.desde(pacientes.save(nuevo));
    }

    /** Historial de citas del paciente (programadas, atendidas y canceladas). */
    @Transactional(readOnly = true)
    public List<CitaRespuesta> citas(Long id) {
        buscar(id);
        return citas.citasDelPaciente(id).stream().map(CitaRespuesta::desde).toList();
    }

    Paciente buscar(Long id) {
        return pacientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("un paciente", id));
    }
}
