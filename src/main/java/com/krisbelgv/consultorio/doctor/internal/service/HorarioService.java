package com.krisbelgv.consultorio.doctor.internal.service;

import com.krisbelgv.consultorio.doctor.commands.FiltrarHorariosCommand;
import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.doctor.Doctor;
import com.krisbelgv.consultorio.doctor.Horario;
import com.krisbelgv.consultorio.doctor.commands.ActualizarHorarioCommand;
import com.krisbelgv.consultorio.doctor.commands.CrearHorarioCommand;
import com.krisbelgv.consultorio.doctor.internal.exception.*;
import com.krisbelgv.consultorio.doctor.internal.repository.HorarioRepository;
import com.krisbelgv.consultorio.shared.ConsultorioProperties;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

@Service
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final DoctorService doctorService;

    private final ConsultorioProperties consultorioConfig;

    public HorarioService(HorarioRepository horarioRepository, DoctorService doctorService,
                          ConsultorioProperties consultorioConfig) {
        this.horarioRepository = horarioRepository;
        this.doctorService = doctorService;
        this.consultorioConfig = consultorioConfig;
    }

    @Transactional
    public Horario crearHorario(CrearHorarioCommand comando){
        Doctor doctor = doctorService.obtenerDoctor(comando.doctorId());
        Horario nuevoHorario = comando.toEntity(doctor);

        validarHorario(null, nuevoHorario.getDiaSemana(), nuevoHorario.getHoraInicio(), nuevoHorario.getHoraFin());

        return horarioRepository.save(nuevoHorario);
    }

    @Transactional(readOnly = true)
    public Page<Horario> paginarHorarios(FiltrarHorariosCommand filtro, Pageable pageable) {
        return horarioRepository.buscarConFiltros(
                filtro.doctorId(),
                filtro.diaSemana(),
                pageable
        );
    }

    @Transactional
    public Horario actualizarHorario(Long horarioId, ActualizarHorarioCommand comando) {
        Horario horarioExistente = buscarHorario(horarioId);
        Doctor doctorExistente = doctorService.obtenerDoctor(comando.doctorId());

        validarHorario(
                horarioExistente.getId(),
                comando.diaSemana(),
                comando.horaInicio(),
                comando.horaFin()
        );

        horarioExistente.actualizarDatos(
                doctorExistente,
                comando.diaSemana(),
                comando.horaInicio(),
                comando.horaFin()
        );

        return  horarioRepository.save(horarioExistente);
    }

    @Transactional
    public void eliminarHorario(Long id) {
        Horario horario = buscarHorario(id);
        horarioRepository.delete(horario);
    }

    @Transactional(readOnly = true)
    public List<Horario> listarHorariosPublicos(Long doctorId) {
        if(!doctorService.estaActivo(doctorId)) {
            throw new DoctorNoEncontradoException(doctorId);
        }
        return horarioRepository.findByDoctorId(doctorId);
    }

    @Transactional(readOnly = true)
    public Horario buscarHorario(Long id) {
        return horarioRepository.findById(id)
                .orElseThrow(() -> new HorarioNoEncontradoException(id));
    }

    private void validarHorario(Long horarioId, DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        validarDuracionMinima(horaInicio, horaFin);
        validarHorarioConsultorio(diaSemana, horaInicio, horaFin);
        validarHorarioDisponible(horarioId, diaSemana, horaInicio, horaFin);
    }

    private void validarDuracionMinima(LocalTime horaInicio, LocalTime horaFin) {
        if(Duration.between(horaInicio, horaFin).toMinutes() < consultorioConfig.getDuracionMinima().toMinutes()) {
            throw new DuracionHorarioInvalidaException(horaInicio, horaFin, consultorioConfig.getDuracionMinima());
        }
    }

    private void validarHorarioConsultorio(DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        if(!consultorioConfig.getDiasPermitidos().contains(diaSemana)) {
            throw new DiaNoPermitidoException(diaSemana, consultorioConfig.getDiasPermitidos());
        }
        if(consultorioConfig.getApertura().isAfter(horaInicio) || consultorioConfig.getCierre().isBefore(horaFin)) {
            throw new HorarioFueraDeRangoException(horaInicio, horaFin,
                    consultorioConfig.getApertura(), consultorioConfig.getCierre());
        }
    }

    private void validarHorarioDisponible(Long horarioId, DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        if(horarioRepository.hayCruceDeHorario(diaSemana, horaInicio, horaFin, horarioId)){
            throw new ConflictoHorarioException(diaSemana, horaInicio, horaFin);
        }
    }
}
