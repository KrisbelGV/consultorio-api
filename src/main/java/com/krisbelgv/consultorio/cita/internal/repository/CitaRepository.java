package com.krisbelgv.consultorio.cita.internal.repository;

import com.krisbelgv.consultorio.cita.Cita;
import com.krisbelgv.consultorio.cita.EstadoCita;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    @Query("""
        SELECT c FROM Cita c
        WHERE (:usuarioId IS NULL OR c.usuario.id = :usuarioId)
            AND (:estado IS NULL OR c.estado = :estado)
            AND (:desde IS NULL OR c.fechaHora >= :desde)
            AND (:hasta IS NULL OR c.fechaHora < :hasta)
            AND (:turno IS NULL OR
                (:turno = 'MANANA' AND FUNCTION('HOUR', c.fechaHora) < 12) OR
                (:turno = 'TARDE' AND FUNCTION('HOUR', c.fechaHora) >= 12))
    """)
    Page<Cita> buscarConFiltros(
            @Param("usuarioId") Long usuarioId,
            @Param("estado") EstadoCita estado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("turno") String turno,
            Pageable pageable
    );
    List<Cita> findByDoctorIdInAndFechaHoraBetween(
            List<Long> doctorIds,
            LocalDateTime inicioDia,
            LocalDateTime finDia

    );
    boolean existsByDoctorIdAndFechaHoraAndEstado(Long doctorId, LocalDateTime fechaHora, EstadoCita estado);
    boolean existsByDoctorIdAndFechaHoraAndIdNotAndEstado(Long doctorId, LocalDateTime fechaHora, Long citaid, EstadoCita estado);
}
