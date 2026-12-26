package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorActivoRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioRequestDTO;
import com.krisbelgv.consultorio.shared.DiaSemana;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalTime;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("PublicController - Tests de integración")
public class PublicControllerTest {

    private static final String BASE_URL = "/api/publico/doctores";
    private static final String BASE_DOCTORES = "/api/doctores";
    private static final String BASE_ESPECIALIDADES = "/api/especialidades";
    private static final String BASE_HORARIOS = "/api/horarios";

    private static final EspecialidadRequestDTO ESP_DERMATOLOGIA = new EspecialidadRequestDTO(
            "Dermatología", "Diagnóstico y tratamiento de la piel."
    );
    private static final DoctorRequestDTO DOCTOR_VALENTINA = new DoctorRequestDTO(
            "Valentina Ríos", "valentina@example.com", "+58 412 1234567", "MPPS-12345", List.of());
    private static final DoctorRequestDTO DOCTOR_CARLOS = new DoctorRequestDTO(
            "Carlos Pérez", "carlos@example.com", "+58 414 7654321", "MPPS-67890", List.of());

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private Long crearEspecialidadYDevolverId(EspecialidadRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_ESPECIALIDADES)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    private Long crearDoctorYDevolverId(DoctorRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_DOCTORES)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    private Long crearDoctorYDevolverId(DoctorRequestDTO base, List<Long> especialidadIds) throws Exception {
        DoctorRequestDTO request = new DoctorRequestDTO(
                base.nombre(), base.correo(), base.telefono(), base.matricula(), especialidadIds);
        return crearDoctorYDevolverId(request);
    }

    private void desactivarDoctor(Long doctorId) throws Exception {
        mockMvc.perform(patch(BASE_DOCTORES + "/{id}/activo", doctorId)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new DoctorActivoRequestDTO(false))))
                .andExpect(status().isOk());
    }

    private Long crearHorarioYDevolverId(Long doctorId) throws Exception {
        HorarioRequestDTO request = new HorarioRequestDTO(
                doctorId, DiaSemana.LUNES, LocalTime.of(8, 0), LocalTime.of(12, 0));
        String response = mockMvc.perform(post(BASE_HORARIOS)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    @Nested
    @DisplayName("GET /api/publico/doctores")
    class PaginarDoctoresPublicos {

        @Test
        @DisplayName("Devuelve 200 sin autenticación con doctores activos")
        void devuelve201SinAuth() throws Exception {
            crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(get(BASE_URL)
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].nombre").value(DOCTOR_VALENTINA.nombre()));
        }

        @Test
        @DisplayName("Filtro especialidadId devuelve doctores de esa especialidad")
        void filtroEspecialidad_devuelveDoctoresDeEspecialidad() throws Exception {
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            crearDoctorYDevolverId(DOCTOR_VALENTINA, List.of(espId));
            crearDoctorYDevolverId(DOCTOR_CARLOS);
            mockMvc.perform(get(BASE_URL)
                            .param("especialidadId", espId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].nombre").value(DOCTOR_VALENTINA.nombre()));
        }

        @Test
        @DisplayName("Doctor inactivo no aparece en el listado")
        void doctorInactivo_noAparece() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            desactivarDoctor(doctorId);

            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/publico/doctores/{id}")
    class BuscarDoctorPublico {
        
        @Test
        @DisplayName("Existente y activo devuelve 200 con especialidades")
        void existenteYActivo_devuelve200() throws Exception {
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA, List.of(espId));

            mockMvc.perform(get(BASE_URL + "/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nombre").value(DOCTOR_VALENTINA.nombre()))
                    .andExpect(jsonPath("$.especialidades.length()").value(1));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(get(BASE_URL + "/{id}", 999))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }

        @Test
        @DisplayName("Inactivo devuelve 404")
        void inactivo_devuelve404() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            desactivarDoctor(id);

            mockMvc.perform(get(BASE_URL + "/{id}", id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }
    }

    @Nested
    @DisplayName("GET /api/publico/horarios")
    class ListarHorariosPublicos {

        @Test
        @DisplayName("Doctor activo con horarios devuelve 200")
        void doctorActivoConHorarios_devuelve200() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/{id}/horarios", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].doctorId").value(doctorId))
                    .andExpect(jsonPath("$[0].diaSemana").value("LUNES"));
        }

        @Test
        @DisplayName("Doctor activo sin horarios devuelve 200")
        void doctorActivoSinHorarios_devuelve200() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            mockMvc.perform(get(BASE_URL + "/{id}/horarios", doctorId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Doctor inexistente devuelve 404")
        void doctorInexistente_devuelve404() throws Exception {
            mockMvc.perform(get(BASE_URL + "/{id}/horarios", 999))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }

        @Test
        @DisplayName("Doctor inactivo devuelve 404")
        void doctorInactivo_devuelve404() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            desactivarDoctor(id);

            mockMvc.perform(get(BASE_URL + "/{id}/horarios", id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }
    }
}
