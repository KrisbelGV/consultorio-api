package com.krisbelgv.consultorio.cita.internal.web;


import com.krisbelgv.consultorio.cita.internal.web.dto.CitaRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorRequestDTO;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AdminCitaController - Tests de integración")
public class AdminCitaControllerTest {

    private static final String BASE_URL = "/api/admin/citas";
    private static final String BASE_CITAS = "/api/citas";
    private static final String BASE_DOCTORES = "/api/doctores";
    private static final String BASE_HORARIOS = "/api/horarios";
    private static final String BASE_USUARIOS = "/api/usuarios";

    private static final UsuarioRequestDTO USUARIO_MARIA = new UsuarioRequestDTO(
            "María Lopéz", "maria@example.com", "+58 412 1234567", "V-12345678", "password123"
    );
    private static final DoctorRequestDTO DOCTOR_VALENTINA = new DoctorRequestDTO(
            "Valentina Ríos", "valentina@example.com", "+58 412 1234567", "MPPS-12345", List.of()
    );
    private static final LocalDateTime LUNES_09 = LocalDateTime.of(2027, 1, 4, 9, 0);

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

        String response = mockMvc.perform(post(BASE_CITAS)
                        .with(authentication(authDeUsuario(usuarioId)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    @Nested
    @DisplayName("GET /api/admin/citas")
    class PaginarCitas {

        @Test
        @DisplayName("ADMIN devuelve 200 con página")
        void adminDevuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            crearCitaYDevolverId(usuarioId);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1));
        }

        @Test
        @DisplayName("ADMIN completa cita devuelve 200")
        void adminCompleta_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            crearCitaYDevolverId(usuarioId);

            mockMvc.perform(get(BASE_URL)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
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
    @DisplayName("PATCH /api/admin/citas/{id}/completar")
    class CompletarCita {
        
        @Test
        @DisplayName("Propio usuario devuelve 200")
        void propioUsuario_devuelve200() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_URL + "/{id}/completar", citaId)
                        .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("COMPLETADA"));
        }

        @Test
        @DisplayName("Cita cancelada devuelve 409")
        void citaCancelada_devuelve409() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_CITAS + "/{id}/cancelar", citaId)
                            .with(authentication(authDeUsuario(usuarioId))))
                    .andExpect(status().isOk());

            mockMvc.perform(patch(BASE_URL + "/{id}/completar", citaId)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Cita ya cancelada"));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(patch(BASE_URL + "/{id}/completar", 999)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_URL + "/{id}/completar", citaId)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long usuarioId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long citaId = crearCitaYDevolverId(usuarioId);

            mockMvc.perform(patch(BASE_URL + "/{id}/completar", citaId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized());
        }
    }
}
