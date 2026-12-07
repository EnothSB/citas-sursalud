/*
 * API REST de pacientes: registrarse, consultar y ver sus citas.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.controlador;

import com.politecnico.citas.dto.CitaRespuesta;
import com.politecnico.citas.dto.PacienteRespuesta;
import com.politecnico.citas.dto.PacienteSolicitud;
import com.politecnico.citas.servicio.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pacientes")
@Tag(name = "Pacientes", description = "Registro y consulta de pacientes")
public class PacienteController {

    private final PacienteService servicio;

    public PacienteController(PacienteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Consultar pacientes")
    public List<PacienteRespuesta> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un paciente por id")
    public PacienteRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar un paciente por documento")
    public PacienteRespuesta buscarPorDocumento(@RequestParam String documento) {
        return servicio.buscarPorDocumento(documento);
    }

    @PostMapping
    @Operation(summary = "Crear (registrar) un paciente")
    public ResponseEntity<PacienteRespuesta> registrar(@Valid @RequestBody PacienteSolicitud datos) {
        PacienteRespuesta creado = servicio.registrar(datos);
        return ResponseEntity.created(URI.create("/pacientes/" + creado.id())).body(creado);
    }

    @GetMapping("/{id}/citas")
    @Operation(summary = "Consultar las citas (historial) de un paciente")
    public List<CitaRespuesta> citas(@PathVariable Long id) {
        return servicio.citas(id);
    }
}
