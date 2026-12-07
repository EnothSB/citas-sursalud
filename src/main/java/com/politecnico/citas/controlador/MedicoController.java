/*
 * API REST de médicos: consultar, agenda, pacientes y disponibilidad.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.controlador;

import com.politecnico.citas.dto.CitaRespuesta;
import com.politecnico.citas.dto.DisponibilidadRespuesta;
import com.politecnico.citas.dto.HorarioSolicitud;
import com.politecnico.citas.dto.MedicoRespuesta;
import com.politecnico.citas.dto.MedicoSolicitud;
import com.politecnico.citas.dto.PacienteRespuesta;
import com.politecnico.citas.servicio.MedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/medicos")
@Tag(name = "Médicos", description = "Médicos, agenda, pacientes y disponibilidad")
public class MedicoController {

    private final MedicoService servicio;

    public MedicoController(MedicoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Consultar médicos (opcional: filtrar por especialidad)")
    public List<MedicoRespuesta> listar(@RequestParam(required = false) String especialidad) {
        return servicio.listar(especialidad);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un médico por id")
    public MedicoRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un médico (administración)")
    public ResponseEntity<MedicoRespuesta> registrar(@Valid @RequestBody MedicoSolicitud datos) {
        MedicoRespuesta creado = servicio.registrar(datos);
        return ResponseEntity.created(URI.create("/medicos/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}/horario")
    @Operation(summary = "Administrar la disponibilidad: cambiar el horario de atención")
    public MedicoRespuesta cambiarHorario(@PathVariable Long id, @Valid @RequestBody HorarioSolicitud horario) {
        return servicio.cambiarHorario(id, horario);
    }

    @GetMapping("/{id}/agenda")
    @Operation(summary = "Visualizar la agenda del médico en una fecha (AAAA-MM-DD)")
    public List<CitaRespuesta> agenda(@PathVariable Long id, @RequestParam LocalDate fecha) {
        return servicio.agenda(id, fecha);
    }

    @GetMapping("/{id}/disponibilidad")
    @Operation(summary = "Consultar las franjas libres del médico en una fecha (AAAA-MM-DD)")
    public DisponibilidadRespuesta disponibilidad(@PathVariable Long id, @RequestParam LocalDate fecha) {
        return servicio.disponibilidad(id, fecha);
    }

    @GetMapping("/{id}/pacientes")
    @Operation(summary = "Consultar los pacientes del médico")
    public List<PacienteRespuesta> pacientes(@PathVariable Long id) {
        return servicio.pacientes(id);
    }
}
