/*
 * Acceso a datos de médicos (Spring Data JPA).
 *
 * Clínica Sur Salud - Sistema de gestión de citas médicas en la nube
 * Estudiante: Enoth Salcedo Blandon
 * Docente: Elizabeth Paola Narváez Paz
 * Materia: Lenguajes de programación para aplicaciones de nube
 * Politécnico Internacional - 2026
 */
package com.politecnico.citas.repositorio;

import com.politecnico.citas.modelo.Medico;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    List<Medico> findAllByOrderByEspecialidadAscNombreAsc();

    List<Medico> findByEspecialidadIgnoreCaseOrderByNombreAsc(String especialidad);

    /**
     * Bloquea la fila del médico mientras se agenda una cita: dos solicitudes al mismo tiempo
     * no pueden quedarse con la misma franja (evita la duplicidad de citas).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Medico m where m.id = :id")
    Optional<Medico> bloquearPorId(@Param("id") Long id);
}
