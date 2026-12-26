package com.krisbelgv.consultorio.doctor.internal.service;

import com.krisbelgv.consultorio.doctor.Especialidad;
import com.krisbelgv.consultorio.doctor.commands.ActualizarEspecialidadCommand;
import com.krisbelgv.consultorio.doctor.commands.CrearEspecialidadCommand;
import com.krisbelgv.consultorio.doctor.commands.FiltrarEspecialidadesCommand;
import com.krisbelgv.consultorio.doctor.internal.exception.EspecialidadNoEncontradaException;
import com.krisbelgv.consultorio.doctor.internal.repository.EspecialidadRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EspecialidadService {

    private final EspecialidadRepository especialidadRepository;

    public EspecialidadService(EspecialidadRepository especialidadRepository) {
        this.especialidadRepository = especialidadRepository;
    }

    @Transactional
    public Especialidad crearEspecialidad(CrearEspecialidadCommand comando) {
        Especialidad nuevaEspecialidad = comando.toEntity();
        return especialidadRepository.save(nuevaEspecialidad);
    }

    @Transactional(readOnly = true)
    public Page<Especialidad> paginarEspecialidades(FiltrarEspecialidadesCommand filtro, Pageable pageable) {
        return especialidadRepository.buscarConFiltros(filtro.nombre(), pageable);
    }

    @Transactional
    public Especialidad actualizarEspecialidad(Long id, ActualizarEspecialidadCommand comando) {
        Especialidad especialidadExistente = buscarEspecialidad(id);
        especialidadExistente.actualizarDatos(comando.nombre(), comando.descripcion());
        return especialidadRepository.save(especialidadExistente);
    }

    @Transactional
    public void eliminarEspecialidad(Long id) {
        Especialidad especialidad = buscarEspecialidad(id);
        especialidadRepository.delete(especialidad);
    }

    @Transactional(readOnly = true)
    public Especialidad buscarEspecialidad(Long id) {
        return especialidadRepository.findById(id)
                .orElseThrow(() -> new EspecialidadNoEncontradaException(List.of(id)));
    }
}
