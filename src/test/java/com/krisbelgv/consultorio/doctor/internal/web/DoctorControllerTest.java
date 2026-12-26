package com.krisbelgv.consultorio.doctor.internal.web;

import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorActivoRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.DoctorUpdateRequestDTO;
import com.krisbelgv.consultorio.doctor.internal.web.dto.EspecialidadRequestDTO;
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

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("DoctorController - Tests de integración")
class DoctorControllerTest {

    private static final String BASE_URL = "/api/doctores";
    private static final String BASE_ESPECIALIDADES = "/api/especialidades";

    private static final EspecialidadRequestDTO ESP_DERMATOLOGIA = new EspecialidadRequestDTO("Dermatología", "Diagnóstico y tratamiento de la piel.");
    private static final EspecialidadRequestDTO ESP_NUTRICION = new EspecialidadRequestDTO("Nutrición", "Evaluación y planificación dietética personalizada.");
    private static final EspecialidadRequestDTO ESP_PEDIATRIA = new EspecialidadRequestDTO("Pediatría", "Atención médica integral para niños y adolescentes.");
    private static final EspecialidadRequestDTO ESP_CARDIOLOGIA = new EspecialidadRequestDTO("Cardiología", "Diagnóstico y tratamiento del corazón.");
    private static final EspecialidadRequestDTO ESP_TRAUMATOLOGIA = new EspecialidadRequestDTO("Traumatología", "Tratamiento de lesiones musculoesqueléticas.");

    private static final DoctorRequestDTO DOCTOR_VALENTINA = new DoctorRequestDTO("Valentina Ríos", "valentina@example.com", "+58 412 1234567", "MPPS-12345", List.of());
    private static final DoctorRequestDTO DOCTOR_CARLOS = new DoctorRequestDTO("Carlos Pérez", "carlos@example.com", "+58 414 7654321", "MPPS-67890", List.of());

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
        String response = mockMvc.perform(post(BASE_URL)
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

    @Nested
    @DisplayName("POST /api/doctores")
    class CrearDoctor {

        @Test
        @DisplayName("Datos válidos sin especialidades devuelve 201")
        void datosValidosSinEspecialidades_devuelve201() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(DOCTOR_VALENTINA)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nombre").value(DOCTOR_VALENTINA.nombre()))
                    .andExpect(jsonPath("$.correo").value(DOCTOR_VALENTINA.correo()))
                    .andExpect(jsonPath("$.telefono").value(DOCTOR_VALENTINA.telefono()))
                    .andExpect(jsonPath("$.activo").value(true))
                    .andExpect(jsonPath("$.especialidades").isEmpty());
        }

        @Test
        @DisplayName("Datos válidos con especialidades devuelve 201")
        void datosValidosConEspecialidades_devuelve201() throws Exception {
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);

            DoctorRequestDTO request = new DoctorRequestDTO(
                    DOCTOR_CARLOS.nombre(), DOCTOR_CARLOS.correo(),
                    DOCTOR_CARLOS.telefono(), DOCTOR_CARLOS.matricula(), List.of(espId)
            );

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.especialidades.length()").value(1))
                    .andExpect(jsonPath("$.especialidades[0].id").value(espId));
        }

        @Test
        @DisplayName("Nombre vacío devuelve 400")
        void nombreVacio_devuelve400() throws Exception {
            DoctorRequestDTO request = new DoctorRequestDTO(
                    "", DOCTOR_VALENTINA.correo(),
                    DOCTOR_VALENTINA.telefono(), DOCTOR_VALENTINA.matricula(), List.of()
            );

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Datos inválidos"))
                    .andExpect(jsonPath("$.errores.nombre").exists());

        }

        @Test
        @DisplayName("Correo inválido devuelve 400")
        void correoInvalido_devuelve400() throws Exception {
            DoctorRequestDTO request = new DoctorRequestDTO(
                    "Ej. correo inválido", "correo-invalido", "000000000",
                    "0000000000", List.of()
            );

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores.correo").exists());

        }

        @Test
        @DisplayName("Correo duplicado devuelve 409")
        void correoDuplicado_devuelve409() throws Exception {
            crearDoctorYDevolverId(DOCTOR_VALENTINA);

            DoctorRequestDTO request = new DoctorRequestDTO(
                    "Ej. correo duplicado", DOCTOR_VALENTINA.correo(), "000000000",
                    "0000000000", List.of()
            );

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Conflicto con datos existentes"));

        }

        @Test
        @DisplayName("Matricula duplicado devuelve 409")
        void matriculaDuplicado_devuelve409() throws Exception {
            crearDoctorYDevolverId(DOCTOR_VALENTINA);

            DoctorRequestDTO request = new DoctorRequestDTO(
                    "Ej. matricula duplicada", "correo@example", "000000000",
                    DOCTOR_VALENTINA.matricula(), List.of()
            );

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("Conflicto con datos existentes"));

        }

        @Test
        @DisplayName("Especialidad inexistente devuelve 404")
        void especialidadInexistente_devuelve404() throws Exception {
            DoctorRequestDTO request = new DoctorRequestDTO(
                    "Ej. especialidad inexistente", "correo@example", "000000000",
                    "0000000000", List.of(999L)
            );

            mockMvc.perform(post(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Especialidad no encontrada"));

        }

        @Test
        @DisplayName("Sin autenticación devuelve 409")
        void sinAutenticación_devuelve409() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(DOCTOR_VALENTINA)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .with(user("user").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(DOCTOR_VALENTINA)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/doctores")
    class PaginarDoctores {

        @Test
        @DisplayName("Datos 200 con página de doctores")
        void devuelve200() throws Exception {
            crearDoctorYDevolverId(DOCTOR_VALENTINA);
            crearDoctorYDevolverId(DOCTOR_CARLOS);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(2));
        }

        @Test
        @DisplayName("incluirEspecialidades=true devuelve especialidades")
        void incluirEspecialidadesTrue_devuelveEspecialidades() throws Exception {
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            crearDoctorYDevolverId(DOCTOR_CARLOS, List.of(espId));

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("incluirEspecialidades", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido[0].especialidades.length()").value(1));
        }

        @Test
        @DisplayName("Filtro activo=true devuelve solo activos")
        void filtroActivo_devuelveSoloActivos() throws Exception {
            Long idValentina = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(patch(BASE_URL + "/{id}/activo", idValentina)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(new DoctorActivoRequestDTO(false))))
                    .andExpect(status().isOk());

            crearDoctorYDevolverId(DOCTOR_CARLOS);
            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("activo", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].nombre").value(DOCTOR_CARLOS.nombre()));
        }

        @Test
        @DisplayName("Filtro especialidadId devuelve solo doctores de esa especialidad")
        void filtroEspecialidads_devuelveDoctoresDeEspecialidad() throws Exception {
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            crearDoctorYDevolverId(DOCTOR_VALENTINA, List.of(espId));
            crearDoctorYDevolverId(DOCTOR_CARLOS);

            mockMvc.perform(get(BASE_URL)
                            .with(user("admin").roles("ADMIN"))
                            .param("especialidadId", espId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.contenido.length()").value(1))
                    .andExpect(jsonPath("$.contenido[0].nombre").value(DOCTOR_VALENTINA.nombre()));
        }
    }

    @Nested
    @DisplayName("GET /api/doctores/{id}")
    class BuscarDoctor {

        @Test
        @DisplayName("Existente devuelve 200 con especialidades")
        void existente_devuelve200() throws Exception {
            Long espId = crearEspecialidadYDevolverId(ESP_DERMATOLOGIA);
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA, List.of(espId));

            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nombre").value(DOCTOR_VALENTINA.nombre()))
                    .andExpect(jsonPath("$.especialidades.length()").value(1));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(get(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Doctor no encontrado"));
        }

        @Test
        @DisplayName("Sin autenticación devuelve 409")
        void sinAutenticación_devuelve409() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(get(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(get(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("PUT /api/doctores/{id}")
    class ActualizarDoctor {

        @Test
        @DisplayName("Datos válidos devuelve 200")
        void datosValidos_devuelve200() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            DoctorUpdateRequestDTO update = new DoctorUpdateRequestDTO(
                    "Valentina actualizada", DOCTOR_VALENTINA.correo(),
                    "0000000000", DOCTOR_VALENTINA.matricula(), true, List.of()
            );

            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nombre").value(update.nombre()));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            DoctorUpdateRequestDTO update = new DoctorUpdateRequestDTO(
                    "Ej. inexistente", "correo@example", "000000000",
                    "0000000000", true, List.of()
            );

            mockMvc.perform(put(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 409")
        void sinAutenticación_devuelve409() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            DoctorUpdateRequestDTO update = new DoctorUpdateRequestDTO(
                    "Valentina actualizada", DOCTOR_VALENTINA.correo(),
                    "0000000000", DOCTOR_VALENTINA.matricula(), true, List.of()
            );
            mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            DoctorUpdateRequestDTO update = new DoctorUpdateRequestDTO(
                    "Valentina actualizada", DOCTOR_VALENTINA.correo(),
                    "0000000000", DOCTOR_VALENTINA.matricula(), true, List.of()
            );
            mockMvc.perform(put(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(update)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE /api/doctores/{id}")
    class EliminarDoctor {

        @Test
        @DisplayName("Existente devuelve 204")
        void existente_devuelve204() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(delete(BASE_URL + "/{id}", 999)
                            .with(user("admin").roles("ADMIN")))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 409")
        void sinAutenticación_devuelve409() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);

            mockMvc.perform(delete(BASE_URL + "/{id}", id)
                            .with(user("user").roles("USER")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("PATCH /api/doctores/{id}/activo")
    class CambiarActivo {

        @Test
        @DisplayName("Activo=false devuelve 200")
        void activoFalse_devuelve200() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(patch(BASE_URL + "/{id}/activo", id)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(new DoctorActivoRequestDTO(false))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.activo").value(false));
        }

        @Test
        @DisplayName("Inexistente devuelve 404")
        void inexistente_devuelve404() throws Exception {
            mockMvc.perform(patch(BASE_URL + "/{id}/activo", 999)
                            .with(user("admin").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(new DoctorActivoRequestDTO(false))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Sin autenticación devuelve 409")
        void sinAutenticación_devuelve409() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(patch(BASE_URL + "/{id}/activo", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(new DoctorActivoRequestDTO(false))))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Con rol USER devuelve 403")
        void conRolUser_devuelve403() throws Exception {
            Long id = crearDoctorYDevolverId(DOCTOR_VALENTINA);
            mockMvc.perform(patch(BASE_URL + "/{id}/activo", id)
                            .with(user("user").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper.writeValueAsString(new DoctorActivoRequestDTO(false))))
                    .andExpect(status().isForbidden());
        }
    }
}
