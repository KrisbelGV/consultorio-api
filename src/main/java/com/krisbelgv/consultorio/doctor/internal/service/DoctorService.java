package com.krisbelgv.consultorio.doctor.internal.service;

import com.krisbelgv.consultorio.doctor.*;
import com.krisbelgv.consultorio.doctor.commands.ActualizarDoctorCommand;
import com.krisbelgv.consultorio.doctor.commands.CrearDoctorCommand;
import com.krisbelgv.consultorio.doctor.commands.FiltrarDoctoresCommand;
import com.krisbelgv.consultorio.doctor.internal.exception.DoctorNoEncontradoException;
import com.krisbelgv.consultorio.doctor.internal.exception.EspecialidadNoEncontradaException;
import com.krisbelgv.consultorio.doctor.internal.repository.DoctorEspecialidadRepository;
import com.krisbelgv.consultorio.doctor.internal.repository.DoctorRepository;
import com.krisbelgv.consultorio.doctor.internal.repository.EspecialidadRepository;
import com.krisbelgv.consultorio.doctor.internal.repository.HorarioRepository;
import com.krisbelgv.consultorio.shared.DiaSemana;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DoctorService implements DoctorApi {

    private final DoctorRepository doctorRepository;
    private final DoctorEspecialidadRepository doctorEspecialidadRepository;
    private final EspecialidadRepository especialidadRepository;
    private final HorarioRepository horarioRepository;

    public DoctorService(DoctorRepository doctorRepository,
                         DoctorEspecialidadRepository doctorEspecialidadRepository,
                         EspecialidadRepository especialidadRepository,
                         HorarioRepository horarioRepository) {
        this.doctorRepository = doctorRepository;
        this.doctorEspecialidadRepository = doctorEspecialidadRepository;
        this.especialidadRepository = especialidadRepository;
        this.horarioRepository = horarioRepository;
    }

    @Transactional
    public DoctorConEspecialidades crearDoctor (CrearDoctorCommand comando) {
        Doctor doctorNuevo = comando.toDoctor();
        Doctor doctorGuardado = doctorRepository.save(doctorNuevo);
        List<Long> ids = (comando.especialidadIds() == null) ? List.of() : comando.especialidadIds();

        List<Especialidad> especialidades = ids.isEmpty()
                ? List.of()
                : validarYObtenerEspecialidades(ids);

        if(!especialidades.isEmpty()) {
            vincularEspecialidades(doctorGuardado, especialidades);
        }

        return DoctorConEspecialidades.fromEntity(doctorGuardado, especialidades);
    }

    @Transactional(readOnly = true)
    public Page<DoctorConEspecialidades> paginarDoctores(FiltrarDoctoresCommand filtro, Pageable pageable) {
        Page<Doctor> pagina = doctorRepository.buscarConFiltros(filtro.activo(), filtro.especialidadId(), pageable);

        if(!filtro.incluirEspecialidades() || pagina.isEmpty()) {
            return pagina.map(d -> new DoctorConEspecialidades(d, List.of()));
        }

        return cargarEspecialidades(pagina);
    }

    @Transactional(readOnly = true)
    public Page<DoctorConEspecialidades> paginarDoctoresPublicos(Long especialidadId, Pageable pageable) {
        Page<Doctor> pagina = doctorRepository.buscarConFiltros(true, especialidadId, pageable);
        return cargarEspecialidades(pagina);
    }

    @Transactional(readOnly = true)
    public DoctorConEspecialidades buscarDoctorConEspecialidades(Long id) {
        return conEspecialidades(obtenerDoctor(id));
    }

    @Transactional(readOnly = true)
    public DoctorConEspecialidades buscarDoctorPublico(Long id) {
        Doctor doctor = doctorRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new DoctorNoEncontradoException(id));
        return conEspecialidades(doctor);
    }

    @Transactional
    public DoctorConEspecialidades actualizarDoctor(Long doctorId, ActualizarDoctorCommand comando) {
        Doctor doctorExistente = obtenerDoctor(doctorId);
        List<Long> ids = (comando.especialidadIds() == null) ? List.of() : comando.especialidadIds();

        doctorExistente.actualizarDatos(
                comando.nombre(),
                comando.correo(),
                comando.telefono(),
                comando.matricula(),
                comando.activo()
        );

        Doctor doctorActualizado = doctorRepository.save(doctorExistente);
        quitarEspecialidades(doctorId);

        List<Especialidad> especialidades = ids.isEmpty()
                ? List.of()
                : validarYObtenerEspecialidades(ids);

        if(!especialidades.isEmpty()) {
            vincularEspecialidades(doctorActualizado, especialidades);
        }

        return DoctorConEspecialidades.fromEntity(doctorActualizado, especialidades);
    }

    @Transactional
    public Doctor cambiarActivo(Long doctorId, Boolean activo) {
        Doctor doctorExistente = obtenerDoctor(doctorId);
        doctorExistente.setActivo(activo);
        return doctorRepository.save(doctorExistente);
    }

    @Transactional
    public void eliminarDoctor(Long id) {
        Doctor doctor = obtenerDoctor(id);
        quitarEspecialidades(id);
        doctorRepository.delete(doctor);
    }

    public Doctor obtenerDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNoEncontradoException(id));
    }

    @Override
    public Optional<Doctor> obtenerDoctorOpcional(Long id) {
        return doctorRepository.findById(id);
    }

    @Override
    public boolean estaActivo(Long id) {
        return doctorRepository.existsByIdAndActivoTrue(id);
    }

    @Override
    public List<Long> obtenerTodosLosDoctoresActivos() {
        return doctorRepository.findByActivoTrue().stream()
                .map(Doctor::getId)
                .toList();
    }

    @Override
    public List<Long> obtenerDoctoresPorEspecialidad(Long especialidadId) {
        if(!especialidadRepository.existsById(especialidadId)) {
            return List.of();
        }
        return doctorEspecialidadRepository.findDoctorIdsByEspecialidadAndActivo(especialidadId);
    }

    @Override
    public List<Horario> obtenerHorarios(Long doctorId, DiaSemana dia) {
        return horarioRepository.findByDoctorIdAndDiaSemana(doctorId, dia);
    }

    @Override
    public List<Horario> obtenerHorarios(List<Long> doctorIds, DiaSemana dia) {
        return horarioRepository.findByDoctorIdInAndDiaSemana(doctorIds, dia);
    }

    @Override
    public boolean ofreceEspecialidad(Long doctorId, Long especialidadId) {
        return doctorEspecialidadRepository.existsByDoctorIdAndEspecialidadId(doctorId, especialidadId);
    }

    @Override
    public Optional<Especialidad> obtenerEspecialidadOpcional(Long especialidadId) {
        return especialidadRepository.findById(especialidadId);
    }

    @Override
    public boolean atiendeEnHorario(Long doctorId, LocalDateTime fechaHora) {
        return horarioRepository.existeHorarioParaHora(
                doctorId,
                DiaSemana.fromJavaDay(fechaHora.getDayOfWeek()),
                fechaHora.toLocalTime()
        );
    }

    private DoctorConEspecialidades conEspecialidades(Doctor doctor) {
        List<Especialidad> especialidades = buscarEspecialidadesPorDoctor(doctor.getId());
        return DoctorConEspecialidades.fromEntity(doctor, especialidades);
    }

    private List<Especialidad> buscarEspecialidadesPorDoctor(Long id){
        return doctorEspecialidadRepository.findEspecialidadesByDoctorId(id);
    }

    private List<Especialidad> validarYObtenerEspecialidades(List<Long> especialidadIds) {
        List<Especialidad> especialidadesExistentes = especialidadRepository.findAllById(especialidadIds);

        if(especialidadesExistentes.size() != especialidadIds.size()) {
            List<Long> idsValidos = especialidadesExistentes.stream()
                    .map(Especialidad::getId)
                    .toList();

            List<Long> idsNoEncontrados = especialidadIds.stream()
                    .filter(id -> !idsValidos.contains(id))
                    .toList();

            throw new EspecialidadNoEncontradaException(idsNoEncontrados);
        }
        return especialidadesExistentes;
    }

    private void vincularEspecialidades(Doctor doctor, List<Especialidad> especialidades) {
        List<DoctorEspecialidad> relaciones = especialidades.stream()
                .map(esp -> new DoctorEspecialidad(doctor, esp))
                .toList();

        doctorEspecialidadRepository.saveAll(relaciones);
    }

    private void quitarEspecialidades(Long doctorId) {
        doctorEspecialidadRepository.deleteByDoctorId(doctorId);
    }

    private Page<DoctorConEspecialidades> cargarEspecialidades(Page<Doctor> pagina) {
        if(pagina.isEmpty()) {
            return pagina.map(d -> new DoctorConEspecialidades(d, List.of()));
        }
        List<Long> doctorIds = pagina.getContent().stream()
                .map(Doctor::getId)
                .toList();
        List<DoctorEspecialidad> relaciones = doctorEspecialidadRepository.findByDoctorIds(doctorIds);
        Map<Long, List<Especialidad>> especialidadesPorDoctor = relaciones.stream()
                .collect(Collectors.groupingBy(
                        de -> de.getDoctor().getId(),
                        Collectors.mapping(DoctorEspecialidad::getEspecialidad, Collectors.toList())
                ));
        return pagina.map(doctor -> new DoctorConEspecialidades(
                doctor,
                especialidadesPorDoctor.getOrDefault(doctor.getId(), List.of())
        ));
    }
}
