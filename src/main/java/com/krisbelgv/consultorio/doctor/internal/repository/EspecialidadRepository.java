package com.krisbelgv.consultorio.doctor.internal.repository;

import com.krisbelgv.consultorio.doctor.Especialidad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {
    @Query("""
            SELECT e FROM Especialidad e
            WHERE (:nombre IS NULL OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
    """)
    Page<Especialidad> buscarConFiltros(
            @Param("nombre") String nombre,
            Pageable pageable
    );
}
