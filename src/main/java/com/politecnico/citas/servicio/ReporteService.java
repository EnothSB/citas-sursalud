/*
 * Reporte para la administración (control centralizado).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.servicio;

import com.politecnico.citas.dto.ReporteRespuesta;
import com.politecnico.citas.modelo.EstadoCita;
import com.politecnico.citas.repositorio.CitaRepository;
import com.politecnico.citas.repositorio.MedicoRepository;
import com.politecnico.citas.repositorio.PacienteRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {

    private final PacienteRepository pacientes;
    private final MedicoRepository medicos;
    private final CitaRepository citas;
    private final Clock reloj;

    public ReporteService(PacienteRepository pacientes, MedicoRepository medicos, CitaRepository citas, Clock reloj) {
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.citas = citas;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public ReporteRespuesta resumen() {
        Map<EstadoCita, Long> porEstado = new EnumMap<>(EstadoCita.class);
        for (EstadoCita estado : EstadoCita.values()) {
            porEstado.put(estado, 0L);
        }
        citas.contarPorEstado().forEach(fila -> porEstado.put(fila.getEstado(), fila.getTotal()));
        List<ReporteRespuesta.FilaMedico> porMedico = citas.contarPorMedico().stream()
                .map(f -> new ReporteRespuesta.FilaMedico(f.getMedicoId(), f.getMedico(), f.getEspecialidad(),
                        f.getTotal(), f.getProgramadas(), f.getAtendidas(), f.getCanceladas()))
                .toList();
        LocalDate hoy = LocalDate.now(reloj);
        long total = porEstado.values().stream().mapToLong(Long::longValue).sum();
        return new ReporteRespuesta(hoy, pacientes.count(), medicos.count(), total, citas.countByFecha(hoy),
                porEstado, porMedico);
    }
}
