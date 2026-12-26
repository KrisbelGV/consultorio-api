package com.krisbelgv.consultorio.doctor.internal.repository;

import com.krisbelgv.consultorio.doctor.DoctorEspecialidad;
import com.krisbelgv.consultorio.doctor.Especialidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DoctorEspecialidadRepository extends JpaRepository<DoctorEspecialidad, Long> {
    @Query("""
        SELECT de.especialidad FROM DoctorEspecialidad de
        WHERE de.doctor.id = :doctorId
    """)
    List<Especialidad> findEspecialidadesByDoctorId(@Param("doctorId") Long doctorId);
    @Query("""
        SELECT de.doctor.id
        FROM DoctorEspecialidad de
        WHERE de.especialidad.id = :especialidadId
            AND de.doctor.activo = true
    """)
    List<Long> findDoctorIdsByEspecialidadAndActivo(@Param("especialidadId") Long especialidadId);
    @Query("""
        SELECT de FROM DoctorEspecialidad de
        WHERE de.doctor.id IN (:doctorIds)
    """)
    List<DoctorEspecialidad> findByDoctorIds(@Param("doctorIds") Collection<Long> doctorIds);
    boolean existsByDoctorIdAndEspecialidadId(Long doctorId, Long especialidadId);
    void deleteByDoctorId(Long doctorId);
}
