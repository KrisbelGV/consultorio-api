package com.krisbelgv.consultorio.doctor.internal.web;

import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadRequestDTO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("EspecialidadController - Tests de integración")
class EspecialidadControllerTest {

    private static final String BASE_URL = "/api/especialidades";

    private static final EspecialidadRequestDTO ESP_DERMATOLOGIA = new EspecialidadRequestDTO(
            "Dermatología", "Diagnóstico y tratamiento de la piel."
    );
    private static final EspecialidadRequestDTO ESP_NUTRICION = new EspecialidadRequestDTO(
            "Nutrición", "Evaluación y planificación dietética personalizada."
    );
    private static final EspecialidadRequestDTO ESP_PEDIATRIA = new EspecialidadRequestDTO(
            "Pediatría", "Atención médica integral para niños y adolescentes."
    );
    private static final EspecialidadRequestDTO ESP_CARDIOLOGIA = new EspecialidadRequestDTO(
            "Cardiología", "Diagnóstico y tratamiento del corazón."
    );
    private static final EspecialidadRequestDTO ESP_TRAUMATOLOGIA = new EspecialidadRequestDTO(
            "Traumatología", "Tratamiento de lesiones musculoesqueléticas."
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    private Long crearEspecialidadYDevolverId(EspecialidadRequestDTO request) throws Exception {
        String response = mockMvc.perform(post(BASE_URL)
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    static Stream<EspecialidadRequestDTO> especialidades() {
        return Stream.of(ESP_DERMATOLOGIA, ESP_NUTRICION, ESP_PEDIATRIA, ESP_CARDIOLOGIA, ESP_TRAUMATOLOGIA);
    }

    @Nested
    @DisplayName("POST /api/especialidades")
    class CrearEspecialidad {

        @ParameterizedTest
        @MethodSource("com.krisbelgv.consultorio.doctor.internal.web.EspecialidadControllerTest#especialidades")
        @DisplayName("Datos válidos devuelve 201")
        void datosValidos_devuelve201(EspecialidadRequestDTO request) throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nombre").value(request.nombre()))
                    .andExpect(jsonPath("$.descripcion").value(request.descripcion()));
        }

        @Test
        @DisplayName("Nombre vacío devuelve 400")
        void nombreVacio_devuelve400() throws Exception {
            EspecialidadRequestDTO request = new EspecialidadRequestDTO("", ESP_DERMATOLOGIA.descripcion());

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Datos inválidos"))
                    .andExpect(jsonPath("$.errores.nombre").exists());
        }

        @Test
        @DisplayName("Nombre duplicado devuelve 409")
        void nombreDuplicado_devuelve409() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_NUTRICION)))
                    .andExpect(status().isCreated());

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_NUTRICION)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Conflicto con datos existentes"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_DERMATOLOGIA)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.title").value("No autenticado"));
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .with(user("user").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_CARDIOLOGIA)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.title").value("Acceso denegado"));
        }
    }

    @Nested
    @DisplayName("GET /api/especialidades")
    class paginarEspecialidades {

        @Test
        @DisplayName("Devuelve 200 con página")
        void devuelve200() throws Exception {
            crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            crearEspecialidadYDevolverId(ESP_NUTRICION);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido").isArray())
                    .andExpect(jsonPath("$.contenido.length()").value(2))
                    .andExpect(jsonPath("$.pagina").value(0));
        }

        @Test
        @DisplayName("Filtro por nombre devuelve coincidencias")
        void filtrarPorNombre_devuelveCoincidencias() throws Exception {
            crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            crearEspecialidadYDevolverId(ESP_NUTRICION);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("nombre", "derma"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].nombre").value(ESP_DERMATOLOGIA.nombre()));
        }
    }

    @Nested
    @DisplayName("GET /api/especialidades/{id}")
    class BuscarEspecialidad {

        @Test
        @DisplayName("Existente devuelve 200")
        void existente_devuelve200() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nombre").value(ESP_DERMATOLOGIA.nombre()))
                    .andExpect(jsonPath("$.descripcion").value(ESP_DERMATOLOGIA.descripcion()));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(get(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Especialidad no encontrada"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);

            mockMvc.perform(get(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.title").value("No autenticado"));
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.title").value("Acceso denegado"));
        }
    }

    @Nested
    @DisplayName("PUT /api/especialidades/{id}")
    class ActualizarEspecialidad {

        @Test
        @DisplayName("Datos válidos devuelve 200")
        void datosValidos_devuelve200() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_CARDIOLOGIA)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value(ESP_CARDIOLOGIA.nombre()))
                    .andExpect(jsonPath("$.descripcion").value(ESP_CARDIOLOGIA.descripcion()));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(put(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_CARDIOLOGIA)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Especialidad no encontrada"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_CARDIOLOGIA)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.title").value("No autenticado"));
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(ESP_CARDIOLOGIA)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.title").value("Acceso denegado"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/especialidades/{id}")
    class EliminarEspecialidad {

        @Test
        @DisplayName("Existente devuelve 204")
        void existente_devuelve204() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_TRAUMATOLOGIA);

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
                    .andExpect(jsonPath("$.title").value("Especialidad no encontrada"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 401")
        void sinAutenticacion_devuelve401() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_TRAUMATOLOGIA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.title").value("No autenticado"));
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearEspecialidadYDevolverId(ESP_TRAUMATOLOGIA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.title").value("Acceso denegado"));
        }
    }
}
