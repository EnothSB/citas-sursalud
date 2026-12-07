/*
 * Carga médicos, pacientes y citas de ejemplo la primera vez que arranca la aplicación.
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.config;

import com.politecnico.citas.modelo.Cita;
import com.politecnico.citas.modelo.Medico;
import com.politecnico.citas.modelo.Paciente;
import com.politecnico.citas.repositorio.CitaRepository;
import com.politecnico.citas.repositorio.MedicoRepository;
import com.politecnico.citas.repositorio.PacienteRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.datos-iniciales", havingValue = "true", matchIfMissing = true)
public class DatosIniciales implements CommandLineRunner {

    private final MedicoRepository medicos;
    private final PacienteRepository pacientes;
    private final CitaRepository citas;
    private final Clock reloj;

    public DatosIniciales(MedicoRepository medicos, PacienteRepository pacientes, CitaRepository citas, Clock reloj) {
        this.medicos = medicos;
        this.pacientes = pacientes;
        this.citas = citas;
        this.reloj = reloj;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (medicos.count() > 0) {
            return;
        }
        Medico general = medicos.save(new Medico("Andrés Felipe Rojas", "Medicina general", "C-101", LocalTime.of(7, 0), LocalTime.of(12, 0)));
        Medico pediatra = medicos.save(new Medico("Catalina Herrera Díaz", "Pediatría", "C-102", LocalTime.of(8, 0), LocalTime.of(13, 0)));
        Medico odonto = medicos.save(new Medico("Julián Castro Mejía", "Odontología", "C-201", LocalTime.of(13, 0), LocalTime.of(18, 0)));
        medicos.save(new Medico("Paola Andrea Vargas", "Ginecología", "C-202", LocalTime.of(9, 0), LocalTime.of(15, 0)));

        Paciente laura = pacientes.save(new Paciente("Laura Gómez Rincón", "1012345678", "3104567890", "laura.gomez@correo.com"));
        Paciente carlos = pacientes.save(new Paciente("Carlos Martínez Peña", "1023456789", "3115678901", "carlos.martinez@correo.com"));
        Paciente sofia = pacientes.save(new Paciente("Sofía Ramírez Torres", "1034567890", "3126789012", "sofia.ramirez@correo.com"));
        pacientes.save(new Paciente("Miguel Ángel Suárez", "1045678901", "3137890123", "miguel.suarez@correo.com"));
        pacientes.save(new Paciente("Valentina Ortiz León", "1056789012", "3148901234", "valentina.ortiz@correo.com"));

        LocalDate manana = LocalDate.now(reloj).plusDays(1);
        citas.save(new Cita(laura, general, manana, LocalTime.of(8, 0)));
        citas.save(new Cita(carlos, general, manana, LocalTime.of(8, 30)));
        citas.save(new Cita(sofia, pediatra, manana, LocalTime.of(9, 0)));
        citas.save(new Cita(laura, odonto, manana.plusDays(1), LocalTime.of(14, 0)));
    }
}
