/*
 * Acceso a datos de pacientes (Spring Data JPA).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.repositorio;

import com.politecnico.citas.modelo.Paciente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    boolean existsByDocumento(String documento);

    Optional<Paciente> findByDocumento(String documento);

    List<Paciente> findAllByOrderByNombreAsc();
}
