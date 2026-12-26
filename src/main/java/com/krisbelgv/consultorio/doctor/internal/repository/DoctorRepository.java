package com.krisbelgv.consultorio.doctor.internal.repository;

import com.krisbelgv.consultorio.doctor.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    @Query("""
        SELECT d FROM Doctor d
        WHERE (:activo IS NULL OR d.activo = :activo)
            AND (:especialidadId IS NULL OR EXISTS (
                SELECT 1 FROM DoctorEspecialidad de
                WHERE de.doctor.id = d.id AND de.especialidad.id = :especialidadId
            ))
    """)
    Page<Doctor> buscarConFiltros(
            @Param("activo") Boolean activo,
            @Param("especialidadId") Long especialidadId,
            Pageable pageable
    );
    boolean existsByIdAndActivoTrue(Long id);
    List<Doctor> findByActivoTrue();
    Optional<Doctor> findByIdAndActivoTrue(Long id);
}
