/*
 * Pruebas de la API REST de punta a punta (controlador, servicio, repositorio y H2 en memoria).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.controlador;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiCitasTest {

    private static final LocalDate DIA = LocalDate.now(ZoneId.of("America/Bogota")).plusDays(10);

    @Autowired
    private MockMvc mvc;

    private ResultActions enviar(String metodo, String url, String json) throws Exception {
        var peticion = switch (metodo) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            default -> throw new IllegalArgumentException(metodo);
        };
        return mvc.perform(peticion.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long idDe(ResultActions resultado) throws Exception {
        String cuerpo = resultado.andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
    }

    private long crearPaciente(String documento) throws Exception {
        return idDe(enviar("POST", "/pacientes", """
                {"nombre":"Laura Gómez","documento":"%s","telefono":"3104567890","correo":"laura@correo.com"}
                """.formatted(documento)).andExpect(status().isCreated()));
    }

    private long crearMedico() throws Exception {
        return idDe(enviar("POST", "/medicos", """
                {"nombre":"Andrés Rojas","especialidad":"Medicina general","consultorio":"C-101","horaInicio":"08:00","horaFin":"10:00"}
                """).andExpect(status().isCreated()));
    }

    private ResultActions pedirCita(long paciente, long medico, LocalDate fecha, String hora) throws Exception {
        return enviar("POST", "/citas", """
                {"pacienteId":%d,"medicoId":%d,"fecha":"%s","hora":"%s"}
                """.formatted(paciente, medico, fecha, hora));
    }

    @Test
    @DisplayName("POST /pacientes crea el paciente y GET /pacientes lo devuelve")
    void crearYConsultarPacientes() throws Exception {
        long id = crearPaciente("1012345678");
        mvc.perform(get("/pacientes")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documento").value("1012345678"));
        mvc.perform(get("/pacientes/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Laura Gómez"));
        mvc.perform(get("/pacientes/buscar").param("documento", "1012345678")).andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @DisplayName("No se registran dos pacientes con el mismo documento (409)")
    void documentoDuplicado() throws Exception {
        crearPaciente("1012345678");
        enviar("POST", "/pacientes", """
                {"nombre":"Otra persona","documento":"1012345678","telefono":"3001112233","correo":"otra@correo.com"}
                """).andExpect(status().isConflict()).andExpect(jsonPath("$.mensaje", containsString("Ya existe")));
    }

    @Test
    @DisplayName("Los datos inválidos del paciente se rechazan con 400 y el detalle de cada campo")
    void pacienteInvalido() throws Exception {
        enviar("POST", "/pacientes", """
                {"nombre":"","documento":"12","telefono":"abc","correo":"no-es-correo"}
                """).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles", hasSize(4)));
    }

    @Test
    @DisplayName("GET /medicos devuelve los médicos registrados")
    void consultarMedicos() throws Exception {
        crearMedico();
        mvc.perform(get("/medicos")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].especialidad").value("Medicina general"))
                .andExpect(jsonPath("$[0].horaInicio").value("08:00"));
    }

    @Test
    @DisplayName("POST /citas crea la cita y no permite otra en la misma franja del médico (sin duplicidad)")
    void crearCitaSinDuplicados() throws Exception {
        long laura = crearPaciente("1012345678");
        long carlos = crearPaciente("1023456789");
        long medico = crearMedico();
        pedirCita(laura, medico, DIA, "08:30").andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.estado").value("PROGRAMADA"))
                .andExpect(jsonPath("$.medico").value("Andrés Rojas"));
        pedirCita(carlos, medico, DIA, "08:30").andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsString("ya tiene una cita")));
    }

    @Test
    @DisplayName("No se agenda fuera del horario del médico ni en una fecha pasada")
    void citaFueraDeHorarioOFechaPasada() throws Exception {
        long paciente = crearPaciente("1012345678");
        long medico = crearMedico();
        pedirCita(paciente, medico, DIA, "15:00").andExpect(status().isConflict());
        pedirCita(paciente, medico, DIA, "08:15").andExpect(status().isConflict());
        pedirCita(paciente, medico, LocalDate.of(2020, 1, 10), "08:00").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /citas/{id} cancela la cita, libera la franja y no deja cancelar dos veces")
    void cancelarCita() throws Exception {
        long laura = crearPaciente("1012345678");
        long carlos = crearPaciente("1023456789");
        long medico = crearMedico();
        long cita = idDe(pedirCita(laura, medico, DIA, "09:00").andExpect(status().isCreated()));
        mvc.perform(delete("/citas/" + cita)).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CANCELADA"));
        mvc.perform(delete("/citas/" + cita)).andExpect(status().isConflict());
        pedirCita(carlos, medico, DIA, "09:00").andExpect(status().isCreated());
        mvc.perform(get("/pacientes/" + laura + "/citas")).andExpect(jsonPath("$[0].estado").value("CANCELADA"));
    }

    @Test
    @DisplayName("Pedir o cancelar algo que no existe responde 404")
    void noEncontrado() throws Exception {
        mvc.perform(delete("/citas/999")).andExpect(status().isNotFound());
        mvc.perform(get("/pacientes/999")).andExpect(status().isNotFound());
        long paciente = crearPaciente("1012345678");
        pedirCita(paciente, 999, DIA, "08:00").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("La disponibilidad del médico no muestra las franjas ocupadas")
    void disponibilidad() throws Exception {
        long paciente = crearPaciente("1012345678");
        long medico = crearMedico();
        pedirCita(paciente, medico, DIA, "08:30").andExpect(status().isCreated());
        mvc.perform(get("/medicos/" + medico + "/disponibilidad").param("fecha", DIA.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horasLibres", hasSize(3)))
                .andExpect(jsonPath("$.horasLibres", not(hasItem("08:30"))));
    }

    @Test
    @DisplayName("El médico ve su agenda y sus pacientes, y administra su horario")
    void agendaPacientesYHorario() throws Exception {
        long paciente = crearPaciente("1012345678");
        long medico = crearMedico();
        long cita = idDe(pedirCita(paciente, medico, DIA, "08:00").andExpect(status().isCreated()));
        mvc.perform(get("/medicos/" + medico + "/agenda").param("fecha", DIA.toString()))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].paciente").value("Laura Gómez"));
        mvc.perform(get("/medicos/" + medico + "/pacientes")).andExpect(jsonPath("$[0].documento").value("1012345678"));
        mvc.perform(patch("/citas/" + cita + "/atender")).andExpect(jsonPath("$.estado").value("ATENDIDA"));
        enviar("PUT", "/medicos/" + medico + "/horario", """
                {"horaInicio":"14:00","horaFin":"16:00"}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.horaInicio").value("14:00"));
        enviar("PUT", "/medicos/" + medico + "/horario", """
                {"horaInicio":"16:00","horaFin":"14:00"}
                """).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("El reporte cuenta pacientes, médicos y citas por estado y por médico")
    void reporte() throws Exception {
        long laura = crearPaciente("1012345678");
        long carlos = crearPaciente("1023456789");
        long medico = crearMedico();
        pedirCita(laura, medico, DIA, "08:00").andExpect(status().isCreated());
        long cancelada = idDe(pedirCita(carlos, medico, DIA, "08:30").andExpect(status().isCreated()));
        mvc.perform(delete("/citas/" + cancelada)).andExpect(status().isOk());
        mvc.perform(get("/reportes/resumen")).andExpect(status().isOk())
                .andExpect(jsonPath("$.pacientes").value(2))
                .andExpect(jsonPath("$.medicos").value(1))
                .andExpect(jsonPath("$.citas").value(2))
                .andExpect(jsonPath("$.citasPorEstado.PROGRAMADA").value(1))
                .andExpect(jsonPath("$.citasPorEstado.CANCELADA").value(1))
                .andExpect(jsonPath("$.citasPorMedico[0].programadas").value(1));
    }

    @Test
    @DisplayName("La documentación OpenAPI (Swagger) se publica en /v3/api-docs")
    void swagger() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/citas/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/pacientes'].post").exists());
    }
}
