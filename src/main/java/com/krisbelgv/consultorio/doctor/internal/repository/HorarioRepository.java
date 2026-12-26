package com.krisbelgv.consultorio.doctor.internal.repository;

import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.doctor.Horario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface HorarioRepository extends JpaRepository<Horario, Long> {
    @Query("""
        SELECT h FROM Horario h
        WHERE (:doctorId IS NULL OR h.doctor.id = :doctorId)
            AND (:diaSemana IS NULL OR h.diaSemana = :diaSemana)
    """)
    Page<Horario> buscarConFiltros(
            @Param("doctorId") Long doctorId,
            @Param("diaSemana") DiaSemana diaSemana,
            Pageable pageable
    );
    @Query("""
        SELECT COUNT(h) > 0 FROM Horario h
        WHERE h.diaSemana = :diaSemana
            AND h.horaInicio < :horaFinNuevo
            AND h.horaFin > :horaInicioNuevo
            AND (:idExcluir IS NULL OR h.id <> :idExcluir)
    """)
    boolean hayCruceDeHorario(
            DiaSemana diaSemana,
            LocalTime horaInicioNuevo,
            LocalTime horaFinNuevo,
            Long idExcluir
    );
    @Query("""
        SELECT count(h) > 0 FROM Horario h
        WHERE h.doctor.id = :doctorId
            AND h.diaSemana = :diaSemana
            AND :hora BETWEEN h.horaInicio AND h.horaFin
    """)
    boolean existeHorarioParaHora(
            @Param("doctorId") Long doctorId,
            @Param("diaSemana") DiaSemana diaSemana,
            @Param("hora") LocalTime hora
    );
    List<Horario> findByDoctorIdAndDiaSemana(Long doctorId, DiaSemana diaSemana);
    List<Horario> findByDoctorIdInAndDiaSemana(Collection<Long> doctorIds, DiaSemana diaSemana);
    List<Horario> findByDoctorId(Long id);
}