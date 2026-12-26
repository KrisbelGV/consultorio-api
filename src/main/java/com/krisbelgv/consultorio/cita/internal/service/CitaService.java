package com.krisbelgv.consultorio.cita.internal.service;

import com.krisbelgv.consultorio.cita.Cita;
import com.krisbelgv.consultorio.cita.EstadoCita;
import com.krisbelgv.consultorio.cita.ResultadoDisponibilidad;
import com.krisbelgv.consultorio.cita.SlotDisponible;
import com.krisbelgv.consultorio.cita.commands.ConsultarDisponibilidadCommand;
import com.krisbelgv.consultorio.cita.commands.CrearCitaCommand;
import com.krisbelgv.consultorio.cita.commands.FiltrarCitasCommand;
import com.krisbelgv.consultorio.cita.internal.event.CitaCanceladaEvent;
import com.krisbelgv.consultorio.cita.internal.exception.*;
import com.krisbelgv.consultorio.cita.internal.repository.CitaRepository;
import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.DoctorApi;
import com.krisbelgv.consultorio.doctor.Especialidad;
import com.krisbelgv.consultorio.doctor.Horario;
import com.krisbelgv.consultorio.shared.ConsultorioProperties;
import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.usuario.Usuario;
import com.krisbelgv.consultorio.usuario.UsuarioApi;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class CitaService {

    private final ApplicationEventPublisher eventPublisher;

    private final CitaRepository citaRepository;
    private final DoctorApi doctorApi;
    private final UsuarioApi usuarioApi;

    private final Counter citasCreadas;
    private final Counter citasCanceladas;

    private final ConsultorioProperties consultorioConfig;

    public CitaService(ApplicationEventPublisher eventPublisher, CitaRepository citaRepository, DoctorApi doctorApi, UsuarioApi usuarioApi,
                       ConsultorioProperties consultorioConfig, MeterRegistry meterRegistry) {
        this.citaRepository = citaRepository;
        this.doctorApi = doctorApi;
        this.usuarioApi = usuarioApi;
        this.consultorioConfig = consultorioConfig;
        this.citasCreadas = meterRegistry.counter("citas.creadas");
        this.citasCanceladas = meterRegistry.counter("citas.canceladas");
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Cita crearCita(CrearCitaCommand comando) {
        Usuario usuario = usuarioApi.obtenerUsuarioAutenticado();
        Doctor doctor = doctorApi.obtenerDoctorOpcional(comando.doctorId())
                .orElseThrow(() -> new CitaDoctorNoEncontradoException(comando.doctorId()));

        Especialidad especialidad = null;
        if(comando.especialidadId() != null) {
            if(!doctorApi.ofreceEspecialidad(comando.doctorId(), comando.especialidadId())){
                throw new EspecialidadNoCoincideException(comando.doctorId(), comando.especialidadId());
            }
            especialidad = doctorApi.obtenerEspecialidadOpcional(comando.especialidadId())
                    .orElseThrow(() -> new CitaEspecialidadNoEncontradaException(List.of(comando.especialidadId())));
        }

        validarDoctorDisponible(doctor.getId(), comando.fechaHora());

        if(citaRepository.existsByDoctorIdAndFechaHoraAndEstado(doctor.getId(), comando.fechaHora(), EstadoCita.PROGRAMADA)){
            throw new HorarioNoDisponibleException(comando.fechaHora());
        }

        Cita cita = comando.toCita(usuario, doctor, especialidad);
        Cita citaGuardada = citaRepository.save(cita);
        citasCreadas.increment();
        return citaGuardada;
    }

    @Transactional(readOnly = true)
    public ResultadoDisponibilidad consultarDisponibilidad(ConsultarDisponibilidadCommand comando){
        LocalDate hoy = LocalDate.now();
        LocalDate desde;
        LocalDate hasta;

        if(comando.fecha() != null) {
            desde = comando.fecha();
            hasta = comando.fecha();
        } else {
            desde = (comando.desde() != null) ? comando.desde() : hoy;
            hasta = (comando.hasta() != null) ? comando.hasta() : desde.plusDays(15);
        }

        if (desde.isBefore(hoy)) {
            desde = hoy;
        }
        
        List<Long> candidatos = resolverCandidatos(comando);
        if(candidatos.isEmpty()) {
            return new ResultadoDisponibilidad(List.of(), null);
        }

        List<SlotDisponible> opciones = new ArrayList<>();
        for(LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)){
            if(!consultorioConfig.getDiasPermitidos().contains(DiaSemana.fromJavaDay(dia.getDayOfWeek()))) {
                continue;
            }
            List<SlotDisponible> slotsDelDia = buscarSlotsDelDia(candidatos, dia);
            opciones.addAll(slotsDelDia);
            if(opciones.size() >= comando.limiteOpciones()) {
                break;
            }
        }

        if(opciones.isEmpty()) {
            return new ResultadoDisponibilidad(List.of(), null);
        }

        List<SlotDisponible> opcionesFinales = opciones;
        if (opciones.size() > comando.limiteOpciones()) {
            opcionesFinales = opciones.subList(0, comando.limiteOpciones());
        }
        LocalDateTime siguienteCursor = opcionesFinales.getLast().fechaHora();
        return new ResultadoDisponibilidad(opcionesFinales, siguienteCursor);
    }

    @Transactional(readOnly = true)
    public Page<Cita> paginarCitas(FiltrarCitasCommand filtro, Pageable pageable) {
        Usuario usuario = usuarioApi.obtenerUsuarioAutenticado();
        return buscarConFiltros(filtro, usuario.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Cita> paginarTodasLasCitas(FiltrarCitasCommand filtro, Pageable pageable) {
        return buscarConFiltros(filtro, null, pageable);
    }

    @Transactional
    public Cita reprogramarCita(Long id, LocalDateTime fechaHora) {
        Usuario usuarioActual = usuarioApi.obtenerUsuarioAutenticado();
        Cita cita = buscarCita(id);

        if(!Objects.equals(cita.getUsuario().getId(), usuarioActual.getId())) {
            throw new CitaNoPerteneceAlUsuarioException(cita.getId());
        }

        if(cita.getEstado() == EstadoCita.CANCELADA) {
            throw new CitaYaCanceladaException(cita.getId());
        }

        if(cita.getFechaHora().equals(fechaHora)) {
            return cita;
        }

        validarDoctorDisponible(cita.getDoctor().getId(), fechaHora);

        if(citaRepository.existsByDoctorIdAndFechaHoraAndIdNotAndEstado(cita.getDoctor().getId(), fechaHora, cita.getId(), EstadoCita.PROGRAMADA)){
            throw new HorarioNoDisponibleException(fechaHora);
        }

        cita.setFechaHora(fechaHora);
        return citaRepository.save(cita);
    }

    @Transactional
    public Cita cancelarCita(Long citaId) {
        Cita cita = buscarCita(citaId);
        Usuario usuarioActual = usuarioApi.obtenerUsuarioAutenticado();
        if(!Objects.equals(cita.getUsuario().getId(), usuarioActual.getId())) {
            throw new CitaNoPerteneceAlUsuarioException(cita.getId());
        }
        if(cita.getEstado() == EstadoCita.CANCELADA) {
            return cita;
        }
        cita.cancelar();
        Cita citaGuardada = citaRepository.save(cita);
        citasCanceladas.increment();
        eventPublisher.publishEvent(new CitaCanceladaEvent(
                citaGuardada.getId(),
                citaGuardada.getUsuario().getId(),
                citaGuardada.getUsuario().getCorreo(),
                citaGuardada.getDoctor().getId(),
                citaGuardada.getDoctor().getNombre()
        ));
        return citaGuardada;
    }

    @Transactional
    public Cita completarCita(Long citaId) {
        Cita cita = buscarCita(citaId);
        if(cita.getEstado() == EstadoCita.CANCELADA) {
            throw new CitaYaCanceladaException(cita.getId());
        }
        if(cita.getEstado() == EstadoCita.COMPLETADA) {
            return cita;
        }
        cita.completar();
        return citaRepository.save(cita);
    }

    private Page<Cita> buscarConFiltros(FiltrarCitasCommand filtro, Long usuarioId, Pageable pageable) {
        return citaRepository.buscarConFiltros(
                usuarioId,
                filtro.estado(),
                toDateTimeInicio(filtro.desde(), filtro.fecha()),
                toDateTimeFin(filtro.hasta(), filtro.fecha()),
                filtro.turno(),
                pageable
        );
    }

    private Cita buscarCita(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new CitaNoEncontradaException(id));
    }
    
    private void validarDoctorDisponible(Long doctorId, LocalDateTime fechaHora) {
        if(!doctorApi.estaActivo(doctorId)){
            throw new DoctorNoDisponibleException(doctorId);
        }
        if(!doctorApi.atiendeEnHorario(doctorId, fechaHora)){
            throw new DoctorFueraDeHorarioException(doctorId);
        }
    }

    private List<Long> resolverCandidatos(ConsultarDisponibilidadCommand comando) {
        if(comando.doctorId() != null && doctorApi.estaActivo(comando.doctorId())) {
            return List.of(comando.doctorId());
        } else if(comando.especialidadId() != null) {
            return doctorApi.obtenerDoctoresPorEspecialidad(comando.especialidadId());
        } else {
            return doctorApi.obtenerTodosLosDoctoresActivos();
        }
    }

    private List<SlotDisponible> buscarSlotsDelDia(List<Long> doctorIds, LocalDate dia) {
        List<Horario> horarios = doctorApi.obtenerHorarios(doctorIds, DiaSemana.fromJavaDay(dia.getDayOfWeek()));
        List<Cita> citas = citaRepository.findByDoctorIdInAndFechaHoraBetween(doctorIds, dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
        return calcularSlotsLibres(horarios, citas, dia);
    }

    private List<SlotDisponible> calcularSlotsLibres(List<Horario> horarios, List<Cita> citasDelDia, LocalDate dia) {
        Map<Long, Set<LocalTime>> horasOcupadasPorDoctor = new HashMap<>();
        for (Cita cita : citasDelDia) {
            Long doctorId = cita.getDoctor().getId();
            LocalTime horaInicio = cita.getFechaHora().toLocalTime();
            horasOcupadasPorDoctor
                    .computeIfAbsent(doctorId, k -> new HashSet<>())
                    .add(horaInicio);
        }

        LocalTime horaMinima = dia.isEqual(LocalDate.now()) ? LocalTime.now() : LocalTime.MIN;
        List<SlotDisponible> slotsLibres = new ArrayList<>();
        for(Horario horario : horarios) {
            LocalTime horaActual = horario.getHoraInicio();
            while(!horaActual.plus(consultorioConfig.getDuracionMinima()).isAfter(horario.getHoraFin())) {
                if (horaActual.isBefore(horaMinima)) {
                    horaActual = horaActual.plus(consultorioConfig.getDuracionMinima());
                    continue;
                }
                Set<LocalTime> citasDelDoctor = horasOcupadasPorDoctor.getOrDefault(horario.getDoctor().getId(), Set.of());

                if(!citasDelDoctor.contains(horaActual)) {
                    SlotDisponible nuevoSlot = new SlotDisponible(
                            horario.getDoctor().getId(),
                            horario.getDoctor().getNombre(),
                            LocalDateTime.of(dia, horaActual)
                    );
                    slotsLibres.add(nuevoSlot);
                }

                horaActual = horaActual.plus(consultorioConfig.getDuracionMinima());
            }
        }

        return slotsLibres;
    }

    private LocalDateTime toDateTimeInicio(LocalDate fecha, LocalDate desde) {
        if(fecha != null) return fecha.atStartOfDay();
        if(desde != null) return desde.atStartOfDay();
        return null;
    }

    private LocalDateTime toDateTimeFin(LocalDate fecha, LocalDate hasta) {
        if(fecha != null) return fecha.plusDays(1).atStartOfDay();
        if(hasta != null) return hasta.plusDays(1).atStartOfDay();
        return null;
    }
}
