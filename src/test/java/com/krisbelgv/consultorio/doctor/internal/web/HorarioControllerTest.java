package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioUpdateRequestDTO;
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
@DisplayName("HorarioController - Tests de integración")
class HorarioControllerTest {

    private static final String BASE_URL = "/api/horarios";
    private static final String BASE_DOCTORES = "/api/doctores";

    private static final DoctorRequestDTO DOCTOR_VALENTINA = new DoctorRequestDTO(
            "Valentina Ríos", "valentina@example.com", "+58 412 1234567",
            "MPPS-12345", List.of());

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private Long crearDoctorYDevolverId(DoctorRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_DOCTORES)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    private Long crearHorarioYDevolverId(HorarioRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_URL)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    private HorarioRequestDTO horario(Long doctorId) {
        return new HorarioRequestDTO(doctorId, DiaSemana.LUNES,
                LocalTime.of(8, 0), LocalTime.of(12, 0));
    }

    @Nested
    @DisplayName("POST /api/horarios")
    class CrearHorarios {

        @Test
        @DisplayName("Datos válidos devuelve 201")
        void datosValidos_devuelve201() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            HorarioRequestDTO request = horario(doctorId);
            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.doctorId").value(doctorId))
                    .andExpect(jsonPath("$.diaSemana").value("LUNES"));
        }

        @Test
        @DisplayName("Doctor inexiste devuelve 404")
        void doctorInexistente_devuelve404() throws Exception {
            HorarioRequestDTO request = horario(999L);

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }

        @Test
        @DisplayName("HoraInicio posterior a horaFin devuelve 400")
        void horaInicioPosterior_devuelve400() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            HorarioRequestDTO request = new HorarioRequestDTO(
                    doctorId, DiaSemana.LUNES, LocalTime.of(12, 0), LocalTime.of(8, 0));

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Día no permitido devuelve 422")
        void diaNoPermitido_devuelve422() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            HorarioRequestDTO request = new HorarioRequestDTO(
                    doctorId, DiaSemana.DOMINGO, LocalTime.of(8, 0), LocalTime.of(12, 0));

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @DisplayName("Horario ocupado devuelve 409")
        void horarioOcupado_devuelve409() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(horario(doctorId));

            HorarioRequestDTO request = new HorarioRequestDTO(
                    doctorId, DiaSemana.LUNES, LocalTime.of(10, 0), LocalTime.of(14, 0));

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Conflicto de horario"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            HorarioRequestDTO request = horario(doctorId);
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            HorarioRequestDTO request = horario(doctorId);
            mockMvc.perform(post(BASE_URL)
                            .with(user("user").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/horarios")
    class PaginarHorarios {

        @Test
        @DisplayName("Datos 200 con pagina")
        void devuelve200() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1));
        }

        @Test
        @DisplayName("Filtro doctorId devuelve solo sus horarios")
        void filtroDoctorId_devuelveSoloSusHorarios() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("doctorId", doctorId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1));
        }

        @Test
        @DisplayName("Filtro diaSemana devuelve solo ese dia")
        void filtroDiaSemana_devuelveSoloEseDia() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("diaSemana", "LUNES"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido[0].diaSemana").value("LUNES"));
        }

        @Test
        @DisplayName("Sin autenticacion devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/horarios/{id}")
    class BuscarHorario {

        @Test
        @DisplayName("Existente devuelve 200")
        void existente_devuelve200() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.diaSemana").value("LUNES"));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(get(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Horario no encontrado"));
        }

        @Test
        @DisplayName("Sin autenticacion devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("PUT /api/horarios/{id}")
    class ActualizarHorario {

        @Test
        @DisplayName("Datos válidos devuelve 200")
        void datosValidos_devuelve200() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            HorarioUpdateRequestDTO update = new HorarioUpdateRequestDTO(
                    doctorId, DiaSemana.MARTES, LocalTime.of(9, 0), LocalTime.of(13, 0));

            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.diaSemana").value("MARTES"));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            HorarioUpdateRequestDTO update = new HorarioUpdateRequestDTO(
                    1L, DiaSemana.MARTES, LocalTime.of(9, 0), LocalTime.of(13, 0));

            mockMvc.perform(put(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            HorarioUpdateRequestDTO update = new HorarioUpdateRequestDTO(
                    doctorId, DiaSemana.MARTES, LocalTime.of(9, 0), LocalTime.of(13, 0));

            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            HorarioUpdateRequestDTO update = new HorarioUpdateRequestDTO(
                    doctorId, DiaSemana.MARTES, LocalTime.of(9, 0), LocalTime.of(13, 0));

            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE /api/horarios/{id}")
    class EliminarHorario {

        @Test
        @DisplayName("Existente devuelve 204")
        void existente_devuelve204() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(delete(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(delete(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Horario no encontrado"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(delete(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.title").value("No autenticado"));
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            Long id = crearHorarioYDevolverId(horario(doctorId));

            mockMvc.perform(delete(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.title").value("Acceso denegado"));
        }
    }
}
