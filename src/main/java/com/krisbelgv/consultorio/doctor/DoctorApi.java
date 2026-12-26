package com.krisbelgv.consultorio.doctor;

import com.krisbelgv.consultorio.shared.DiaSemana;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DoctorApi {
    Optional<Doctor> obtenerDoctorOpcional(Long id);
    Doctor obtenerDoctor(Long id);
    boolean estaActivo(Long id);
    boolean ofreceEspecialidad(Long doctorId, Long especialidadId);
    Optional<Especialidad> obtenerEspecialidadOpcional(Long especialidadId);
    List<Long> obtenerTodosLosDoctoresActivos();
    List<Long> obtenerDoctoresPorEspecialidad(Long especialidadId);
    List<Horario> obtenerHorarios(Long doctorId, DiaSemana dia);
    List<Horario> obtenerHorarios(List<Long> doctorIds, DiaSemana dia);
    boolean atiendeEnHorario(Long doctorId, LocalDateTime fechaHora);
}
