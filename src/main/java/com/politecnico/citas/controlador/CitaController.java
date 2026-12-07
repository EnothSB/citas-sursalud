/*
 * API REST de citas: consultar, crear, cancelar y atender.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.controlador;

import com.politecnico.citas.dto.CitaRespuesta;
import com.politecnico.citas.dto.CitaSolicitud;
import com.politecnico.citas.modelo.EstadoCita;
import com.politecnico.citas.servicio.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/citas")
@Tag(name = "Citas", description = "Solicitud, consulta y cancelación de citas")
public class CitaController {

    private final CitaService servicio;

    public CitaController(CitaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Consultar citas (opcional: filtrar por fecha y estado)")
    public List<CitaRespuesta> listar(@RequestParam(required = false) LocalDate fecha,
            @RequestParam(required = false) EstadoCita estado) {
        return servicio.listar(fecha, estado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una cita por id")
    public CitaRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear (solicitar) una cita")
    public ResponseEntity<CitaRespuesta> solicitar(@Valid @RequestBody CitaSolicitud datos) {
        CitaRespuesta creada = servicio.solicitar(datos);
        return ResponseEntity.created(URI.create("/citas/" + creada.id())).body(creada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar una cita (queda en el historial con estado CANCELADA)")
    public CitaRespuesta cancelar(@PathVariable Long id) {
        return servicio.cancelar(id);
    }

    @PatchMapping("/{id}/atender")
    @Operation(summary = "Marcar una cita como atendida (médico)")
    public CitaRespuesta atender(@PathVariable Long id) {
        return servicio.atender(id);
    }
}
