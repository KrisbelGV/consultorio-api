package com.krisbelgv.consultorio.usuario.internal.web;

import com.krisbelgv.consultorio.usuario.Usuario;
import com.krisbelgv.consultorio.usuario.internal.repository.UsuarioRepository;
import com.krisbelgv.consultorio.usuario.internal.service.UsuarioUserDetails;
import com.krisbelgv.consultorio.usuario.internal.web.dto.CambiarPasswordRequestDTO;
import com.krisbelgv.consultorio.usuario.internal.web.dto.UsuarioRequestDTO;
import com.krisbelgv.consultorio.usuario.internal.web.dto.UsuarioUpdateRequestDTO;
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
@DisplayName("UsuarioController - Tests de integración")
public class UsuarioControllerTest {

    private static final String BASE_URL = "/api/usuarios";

    private static final UsuarioRequestDTO USUARIO_MARIA = new UsuarioRequestDTO(
            "María Lopéz", "maria@example.com", "+58 412 1234567", "V-12345678", "password123"
    );
    private static final UsuarioRequestDTO USUARIO_PEDRO = new UsuarioRequestDTO(
            "Pedro Gómez", "pedro@example.com", "+58 412 7654321", "V-87654321", "password456"
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Long crearUsuarioYDevolverId(UsuarioRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_URL)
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

    @Nested
    @DisplayName("POST /api/usuarios")
    class CrearUsuario {

        @Test
        @DisplayName("Datos válidos devuelve 201")
        void datosValidos_devuelve201() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(USUARIO_MARIA)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nombre").value(USUARIO_MARIA.nombre()))
                    .andExpect(jsonPath("$.correo").value(USUARIO_MARIA.correo()));
        }

        @Test
        @DisplayName("Correo inválido devuelve 400")
        void correoInvalido_devuelve400() throws Exception {
            UsuarioRequestDTO request = new UsuarioRequestDTO(
                    "Ej. correo inválido", "correo-invalido", "000000000",
                    "0000000000", "0000000000"
            );

            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Datos inválidos"))
                    .andExpect(jsonPath("$.errores.correo").exists());

        }

        @Test
        @DisplayName("Password corta devuelve 400")
        void passwordCorta_devuelve400() throws Exception {
            UsuarioRequestDTO request = new UsuarioRequestDTO(
                    "Ej. password corta", "correo@example", "000000000",
                    "0000000000", "123"
            );

            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.password").exists());

        }

        @Test
        @DisplayName("Correo duplicado devuelve 409")
        void correoDuplicado_devuelve409() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);

            UsuarioRequestDTO request = new UsuarioRequestDTO(
                    "Ej. correo duplicado", USUARIO_MARIA.correo(), "000000000",
                    "0000000000", "0000000000"
            );

            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Conflicto con datos existentes"));

        }

        @Test
        @DisplayName("CI duplicado devuelve 409")
        void ciDuplicado_devuelve409() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);

            UsuarioRequestDTO request = new UsuarioRequestDTO(
                    "Ej. ci duplicado", "correo@example", "000000000",
                    USUARIO_MARIA.ci(), "0000000000"
            );

            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Conflicto con datos existentes"));

        }
    }

    @Nested
    @DisplayName("GET /api/usuarios")
    class PaginarUsuarios {

        @Test
        @DisplayName("ADMIN devuelve 200 con página")
        void admin_devuelve200() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);
            crearUsuarioYDevolverId(USUARIO_PEDRO);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(2));
        }

        @Test
        @DisplayName("Filtro por nombre devuelve coincidencias")
        void filtroPorNombre_devuelveCoincidencias() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);
            crearUsuarioYDevolverId(USUARIO_PEDRO);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("nombre", "maría"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].nombre").value(USUARIO_MARIA.nombre()));
        }

        @Test
        @DisplayName("Filtro por correo devuelve coincidencias")
        void filtroPorCorreo_devuelveCoincidencias() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);
            crearUsuarioYDevolverId(USUARIO_PEDRO);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("correo", "pedro"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].correo").value(USUARIO_PEDRO.correo()));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticación_devuelve401() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);
            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            crearUsuarioYDevolverId(USUARIO_MARIA);
            mockMvc.perform(get(BASE_URL)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/doctores/{id}")
    class BuscarUsuario {
        
        @Test
        @DisplayName("Propio usuario devuelve 200")
        void existente_devuelve200() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(authentication(authDeUsuario(id))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nombre").value(USUARIO_MARIA.nombre()));
        }

        @Test
        @DisplayName("ADMIN intenta acceder a cualquier usuario devuelve 200")
        void adminAccedeAOtro_devuelve200() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(authentication(authDeAdmin(id))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id));
        }

        @Test
        @DisplayName("Otro usuario intenta acceder devuelve 403")
        void otroUsuario_devuelve403() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);

            mockMvc.perform(get(BASE_URL + "/{id}", mariaId)
                            .with(authentication(authDeUsuario(pedroId))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(get(BASE_URL + "/{id}", 999)
                            .with(authentication(authDeAdmin(id))))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Usuario no encontrado"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(get(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("PUT /api/usuarios/{id}")
    class ActualizarUsuario {

        @Test
        @DisplayName("Propio usuario devuelve 200")
        void propioUsuario_devuelve200() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            UsuarioUpdateRequestDTO update = new UsuarioUpdateRequestDTO(
                    "María actualizada", USUARIO_MARIA.correo(),
                    USUARIO_MARIA.telefono(), USUARIO_MARIA.ci()
            );

            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(authentication(authDeUsuario(id)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value(update.nombre()));
        }

        @Test
        @DisplayName("ADMIN actualiza cualquier usuario devuelve 200")
        void adminActualizaOtro_devuelve200() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            UsuarioUpdateRequestDTO update = new UsuarioUpdateRequestDTO(
                    "María actualizada por admin", USUARIO_MARIA.correo(),
                    USUARIO_MARIA.telefono(), USUARIO_MARIA.ci()
            );

            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(authentication(authDeAdmin(id)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value(update.nombre()));
        }

        @Test
        @DisplayName("Otro usuario intenta actualizar devuelve 403")
        void otroUsuario_devuelve403() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);

            UsuarioUpdateRequestDTO update = new UsuarioUpdateRequestDTO(
                    "Hackeado", USUARIO_MARIA.correo(),
                    USUARIO_MARIA.telefono(), USUARIO_MARIA.ci()
            );

            mockMvc.perform(put(BASE_URL + "/{id}", mariaId)
                            .with(authentication(authDeUsuario(pedroId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            UsuarioUpdateRequestDTO update = new UsuarioUpdateRequestDTO(
                    "Ej. inexistente", "correo@example",
                    "000000000", "0000000000"
            );

            mockMvc.perform(put(BASE_URL + "/{id}", 999)
                            .with(authentication(authDeAdmin(id)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PATCH /api/doctores/{id}/password")
    class CambiarPassword {

        @Test
        @DisplayName("Propio usuario con password correcta devuelve 200")
        void propioUsuarioCorrecto_devuelve200() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            CambiarPasswordRequestDTO request = new CambiarPasswordRequestDTO(
                    USUARIO_MARIA.password(), "nuevoPassword123"
            );

            mockMvc.perform(patch(BASE_URL + "/{id}/password", id)
                            .with(authentication(authDeUsuario(id)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Password actual incorrecta devuelve 401")
        void propioActualIncorrecto_devuelve401() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            CambiarPasswordRequestDTO request = new CambiarPasswordRequestDTO(
                    "passwordIncorrecta", "nuevoPassword123"
            );

            mockMvc.perform(patch(BASE_URL + "/{id}/password", id)
                            .with(authentication(authDeUsuario(id)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.title").value("Credenciales inválidas"));
        }

        @Test
        @DisplayName("Otro usuario intenta cambiar el password devuelve 403")
        void otroUsuario_devuelve403() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);

            CambiarPasswordRequestDTO request = new CambiarPasswordRequestDTO(
                    "passwordIncorrecta", "hackeada123"
            );

            mockMvc.perform(patch(BASE_URL + "/{id}/password", mariaId)
                            .with(authentication(authDeUsuario(pedroId)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            CambiarPasswordRequestDTO request = new CambiarPasswordRequestDTO(
                    "passwordIncorrecta", "hackeada123"
            );

            mockMvc.perform(patch(BASE_URL + "/{id}/password", 999)
                            .with(authentication(authDeAdmin(id)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/usuarios/{id}")
    class EliminarUsuario {
        
        @Test
        @DisplayName("Propio usuario devuelve 204")
        void propioUsuario_devuelve204() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id)
                        .with(authentication(authDeUsuario(id))))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("ADMIN elimina cualquier usuario devuelve 204")
        void adminEliminaOtro_devuelve204() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);

            mockMvc.perform(delete(BASE_URL + "/{id}", pedroId)
                        .with(authentication(authDeAdmin(mariaId))))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Otro usuario intenta eliminar devuelve 403")
        void otroUsuario_devuelve403() throws Exception {
            Long mariaId = crearUsuarioYDevolverId(USUARIO_MARIA);
            Long pedroId = crearUsuarioYDevolverId(USUARIO_PEDRO);

            mockMvc.perform(delete(BASE_URL + "/{id}", mariaId)
                            .with(authentication(authDeUsuario(pedroId))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);
            mockMvc.perform(delete(BASE_URL + "/{id}", 999)
                            .with(authentication(authDeAdmin(id))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long id = crearUsuarioYDevolverId(USUARIO_MARIA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized());
        }
    }
}
