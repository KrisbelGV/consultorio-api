package com.krisbelgv.consultorio.cita.internal.web;

import com.krisbelgv.consultorio.cita.internal.web.dto.CitaRequestDTO;
import com.krisbelgv.consultorio.cita.internal.web.dto.ReprogramarCitaRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.HorarioRequestDTO;
import com.krisbelgv.consultorio.shared.DiaSemana;
import com.krisbelgv.consultorio.usuario.Usuario;
import com.krisbelgv.consultorio.usuario.internal.repository.UsuarioRepository;
import com.krisbelgv.consultorio.usuario.internal.service.UsuarioUserDetails;
import com.krisbelgv.consultorio.usuario.internal.web.dto.UsuarioRequestDTO;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("CitaController - Tests de integración")
public class CitaControllerTest {

    private static final String BASE_URL = "/api/citas";
    private static final String BASE_DOCTORES = "/api/doctores";
    private static final String BASE_ESPECIALIDADES = "/api/especialidades";
    private static final String BASE_HORARIOS = "/api/horarios";
    private static final String BASE_USUARIOS = "/api/usuarios";

    private static final UsuarioRequestDTO USUARIO_MARIA = new UsuarioRequestDTO(
            "María Lopéz", "maria@example.com", "+58 412 1234567", "V-12345678", "password123"
    );
    private static final UsuarioRequestDTO USUARIO_PEDRO = new UsuarioRequestDTO(
            "Pedro Gómez", "pedro@example.com", "+58 412 7654321", "V-87654321", "password456"
    );
    private static final DoctorRequestDTO DOCTOR_VALENTINA = new DoctorRequestDTO(
            "Valentina Ríos", "valentina@example.com", "+58 412 1234567", "MPPS-12345", List.of()
    );
    private static final EspecialidadRequestDTO ESP_DERMATOLOGIA = new EspecialidadRequestDTO(
            "Dermatología", "Diagnóstico y tratamiento de la piel."
    );

    private static final LocalDateTime LUNES_09 = LocalDateTime.of(2027, 1, 4, 9, 0);
    private static final LocalDateTime LUNES_10 = LocalDateTime.of(2027, 1, 4, 10, 0);
    private static final LocalDateTime MARTES_09 = LocalDateTime.of(2027, 1, 5, 9, 0);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Long crearUsuarioYDevolverId(UsuarioRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_USUARIOS)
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

    private Long crearEspecialidadYDevolverId(EspecialidadRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_ESPECIALIDADES)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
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

    private Authentication authDeAdmin(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        UsuarioUserDetails userDetails = new UsuarioUserDetails(usuario);
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        return new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
    }

    private Authentication authDeUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        UsuarioUserDetails userDetails = new UsuarioUserDetails(usuario);
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    private Long crearCitaYDevolverId(Long usuarioId) throws Exception {
        Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
        crearHorarioYDevolverId(doctorId);
        CitaRequestDTO request = new CitaRequestDTO(doctorId, null, LUNES_09, "Revisión");
        
        String response = mockMvc.perform(post(BASE_URL)
                        .with(authentication(authDeUsuario(usuarioId)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    @Nested
    @DisplayName("POST /api/citas")
    class CrearCita {

        @Test
        @DisplayName("Datos válidos devuelve 201")
        void datosValidos_devuelve201() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            CitaRequestDTO request = new CitaRequestDTO(doctorId, null, LUNES_09, "Revisión");

            mockMvc.perform(post(BASE_URL)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.doctorId").value(doctorId))
                    .andExpect(jsonPath("$.estado").value("PROGRAMADA"));
        }

        @Test
        @DisplayName("Doctor inexistente devuelve 404")
        void doctorInexistente_devuelve404() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);

            CitaRequestDTO request = new CitaRequestDTO(999L, null, LUNES_09, "Revisión");

            mockMvc.perform(post(BASE_URL)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }

        @Test
        @DisplayName("Doctor fuera de horario devuelve 422")
        void doctorFueraDeHorario_devuelve422() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            CitaRequestDTO request = new CitaRequestDTO(doctorId, null, MARTES_09, "Revisión");

            mockMvc.perform(post(BASE_URL)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @DisplayName("Horario ocupado devuelve 409")
        void horarioOcupado_devuelve409() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            CitaRequestDTO request = new CitaRequestDTO(doctorId, null, LUNES_09, "Revisión");

            mockMvc.perform(post(BASE_URL)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());

            mockMvc.perform(post(BASE_URL)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            CitaRequestDTO request = new CitaRequestDTO(doctorId, null, LUNES_09, "Revisión");

            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/citas/disponibilidad")
    class ConsultarDisponibilidad {

        @Test
        @DisplayName("Sin filtros devuelve 200")
        void sinFiltros_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.opciones").isArray());
        }

        @Test
        @DisplayName("Con doctorId devuelve 200")
        void conDoctorId_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("doctorId", doctorId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.opciones").isArray());
        }
        
        @Test
        @DisplayName("Con especialidadId devuelve 200")
        void conEspecialidadId_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA, List.of(espId));
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("especialidadId", espId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.opciones").isArray());
        }

        @Test
        @DisplayName("Con fecha exacta devuelve 200")
        void conFechaExacta_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("fecha", "2027-01-04"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.opciones").isArray());
        }

        @Test
        @DisplayName("Fecha fuera de rango devuelve 422")
        void fechaFueraDeRango_devuelve422() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("fecha", "2030-01-04"))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @DisplayName("Con rango desde/hasta válido devuelve 200")
        void conRangoDesdeHasta_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("desde", "2027-01-04")
                            .param("hasta", "2027-01-10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.opciones").isArray());
        }

        @Test
        @DisplayName("Con especialidadId inexistente devuelve 200 con opciones vacías")
        void ConEspecialidadInexistente_devuelve200Vacio() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("especialidadId", "999"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.opciones").isArray())
                    .andExpect(jsonPath("$.opciones").isEmpty());
        }

        @Test
        @DisplayName("Combinar fecha y desde devuelve 422")
        void combinarFechaYDesde_devuelve422() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad")
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("fecha", "2027-01-01")
                            .param("desde", "2027-01-01"))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long doctorId = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearHorarioYDevolverId(doctorId);

            mockMvc.perform(get(BASE_URL + "/disponibilidad"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/citas")
    class PaginarCitas {

        @Test
        @DisplayName("Sin filtros devuelve 200")
        void devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            crearCitaYDevolverId(usuarioId);

            mockMvc.perform(get(BASE_URL)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1));
        }

        @Test
        @DisplayName("Filtro estado PROGRAMADA devuelve coincidencias")
        void filtroPorEstado_devuelveCoincidencias() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            crearCitaYDevolverId(usuarioId);

            mockMvc.perform(get(BASE_URL)
                        .with(authentication(authDeUsuario(usuarioId)))
                        .param("estado", "PROGRAMADA"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            crearCitaYDevolverId(usuarioId);

            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("PATCH /api/citas/{id}/cancelar")
    class CancelaCita {

        @Test
        @DisplayName("Propio usuario devuelve 200")
        void propioUsuario_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_URL + "/{id}/cancelar", citaId)
                            .with(authentication(authDeUsuario(usuarioId))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("CANCELADA"));
        }

        @Test
        @DisplayName("Otro usuario devuelve 403")
        void otroUsuario_devuelve403() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);
            Long citaId = crearCitaYDevolverId(mariaId);

            ReprogramarCitaRequestDTO request = new ReprogramarCitaRequestDTO(LUNES_10);

            mockMvc.perform(patch(BASE_URL + "/{id}/cancelar", citaId)
                            .with(authentication(authDeUsuario(pedroId))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(patch(BASE_URL + "/{id}/cancelar", 999)
                            .with(authentication(authDeUsuario(usuarioId))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_URL + "/{id}/cancelar", citaId))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("PATCH /api/citas/{id}/reprogramar")
    class ReprogramarCita {

        @Test
        @DisplayName("Propio usuario devuelve 200")
        void propioUsuario_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            ReprogramarCitaRequestDTO request = new ReprogramarCitaRequestDTO(LUNES_10);

            mockMvc.perform(patch(BASE_URL + "/{id}/reprogramar", citaId)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Otro usuario devuelve 403")
        void otroUsuario_devuelve403() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);
            Long citaId = crearCitaYDevolverId(mariaId);

            ReprogramarCitaRequestDTO request = new ReprogramarCitaRequestDTO(LUNES_10);

            mockMvc.perform(patch(BASE_URL + "/{id}/reprogramar", citaId)
                            .with(authentication(authDeUsuario(pedroId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Cita cancelada devuelve 409")
        void citaCancelada_devuelve409() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_URL + "/{id}/cancelar", citaId)
                            .with(authentication(authDeUsuario(usuarioId))))
                    .andExpect(status().isOk());

            ReprogramarCitaRequestDTO request = new ReprogramarCitaRequestDTO(LUNES_10);

            mockMvc.perform(patch(BASE_URL + "/{id}/reprogramar", citaId)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Cita ya cancelada"));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);

            ReprogramarCitaRequestDTO request = new ReprogramarCitaRequestDTO(LUNES_10);

            mockMvc.perform(patch(BASE_URL + "/{id}/reprogramar", 999)
                            .with(authentication(authDeUsuario(usuarioId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            ReprogramarCitaRequestDTO request = new ReprogramarCitaRequestDTO(LUNES_10);

            mockMvc.perform(patch(BASE_URL + "/{id}/reprogramar", citaId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }
    }
}
