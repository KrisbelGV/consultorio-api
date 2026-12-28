# Consultorio API

API REST para gestionar doctores, especialidades, horarios, usuarios y citas de un consultorio médico. Permite agendar citas con validación de disponibilidad, reglas de horario configurables y seguridad por roles (ADMIN y USER).

---

## Cómo ejecutar

Requisitos: JDK 21, Maven.

Comando:
```bash
mvn spring-boot:run
```

Puerto: 8080

Credenciales de prueba:

| Correo | Contraseña | Rol |
| :--- | :--- | :--- |
| admin@example.com | admin123 | ADMIN |
| user@example.com | user123 | USER |
| maria@example.com | maria123 | USER |

URLs útiles:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Actuator Health: http://localhost:8080/actuator/health
- Actuator Metrics: http://localhost:8080/actuator/metrics (requiere ADMIN)

Nota: al arrancar, data.sql carga datos de ejemplo si la base de datos está vacía. La base de datos H2 se crea en ./data/consultorio.

---

## Stack tecnológico

Java 21, Spring Boot 4.1.1, Spring Modulith 2.1.1, Spring Security (HTTP Basic + roles), Spring Data JPA + Hibernate 7, H2 (archivo), SpringDoc OpenAPI 3, Spring Boot Actuator + Micrometer, JUnit 5 + MockMvc.

---

## Arquitectura

Monolito modular con Spring Modulith. Módulos:

| Módulo | Responsabilidad |
| :--- | :--- |
| doctor | Gestión de doctores, especialidades y horarios. Expone DoctorApi. |
| usuario | Gestión de usuarios, autenticación (UserDetailsService) y roles. Expone UsuarioApi. |
| cita | Gestión de citas, disponibilidad, reprogramación y cancelación. Consume DoctorApi y UsuarioApi. |
| shared | Elementos transversales: ProblemDetail, ErrorType, ConsultorioProperties, DiaSemana, PaginaResponse, FechaValidador, GlobalExceptionHandler. |
| config | SecurityConfig, OpenApiConfig, handlers de seguridad. |

Principios aplicados:
- Encapsulación por módulo: cada módulo expone solo lo necesario (DoctorApi, UsuarioApi, @NamedInterface en shared). Los tipos internos viven en internal. ModularityTest verifica los límites.
- Bajo acoplamiento: cita depende de doctor y usuario solo a través de sus APIs públicas.
- Commands: las operaciones de negocio reciben Commands (records); el controlador convierte DTOs a Commands.
- DTOs web: los controladores reciben y devuelven DTOs; el servicio trabaja con entidades y objetos de dominio.
- RFC 9457 (ProblemDetail): todos los errores siguen el formato estándar, con type, title, status, detail e instance.
- Eventos de dominio: al cancelar una cita se publica CitaCanceladaEvent, que un @TransactionalEventListener simula notificar (log). Esto desacopla la notificación de la lógica de cancelación.
- Configuración externalizada: ConsultorioProperties (@ConfigurationProperties) define apertura, cierre, días permitidos y duración mínima.

---

## Modelo de datos

Entidades y relaciones principales:

| Entidad | Campos clave | Relaciones / Restricciones |
| :--- | :--- | :--- |
| Doctor | id, nombre, correo, telefono, matricula, fechaIngreso, activo | unique correo, unique matricula |
| Especialidad | id, nombre, descripcion | unique nombre |
| DoctorEspecialidad | id, doctor_id, especialidad_id | unique (doctor_id, especialidad_id) |
| Horario | id, doctor_id, diaSemana, horaInicio, horaFin | FK doctor_id; no puede haber dos horarios superpuestos en el mismo día |
| Usuario | id, nombre, correo, telefono, ci, password, rol | unique correo, unique ci |
| Cita | id, usuario_id, doctor_id, especialidad_id, fechaHora, motivo, estado | FK usuario_id, doctor_id, especialidad_id; unique (doctor_id, fecha_hora, estado) |

---

## Endpoints

### Doctores (/api/doctores) — ADMIN
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| POST | /api/doctores | Crear doctor (especialidades opcionales). |
| GET | /api/doctores | Paginar doctores (filtros activo, especialidadId, incluirEspecialidades). |
| GET | /api/doctores/{id} | Obtener doctor con especialidades. |
| PUT | /api/doctores/{id} | Actualizar doctor y reemplazar especialidades. |
| DELETE | /api/doctores/{id} | Eliminar doctor. |
| PATCH | /api/doctores/{id}/activo | Cambiar estado activo. |

### Especialidades (/api/especialidades) — ADMIN
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| POST | /api/especialidades | Crear especialidad. |
| GET | /api/especialidades | Paginar especialidades (filtro nombre). |
| GET | /api/especialidades/{id} | Obtener especialidad. |
| PUT | /api/especialidades/{id} | Actualizar especialidad. |
| DELETE | /api/especialidades/{id} | Eliminar especialidad. |

### Horarios (/api/horarios) — ADMIN
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| POST | /api/horarios | Crear horario para un doctor. |
| GET | /api/horarios | Paginar horarios (filtros doctorId, diaSemana). |
| GET | /api/horarios/{id} | Obtener horario. |
| PUT | /api/horarios/{id} | Actualizar horario. |
| DELETE | /api/horarios/{id} | Eliminar horario. |

### Usuarios (/api/usuarios)
| Método | Ruta | Rol | Descripción |
| :--- | :--- | :--- | :--- |
| POST | /api/usuarios | Público | Registrar usuario (siempre ROLE_USER). |
| GET | /api/usuarios | ADMIN | Paginar usuarios (filtros nombre, correo). |
| GET | /api/usuarios/{id} | Propio o ADMIN | Obtener usuario. |
| PUT | /api/usuarios/{id} | Propio o ADMIN | Actualizar datos personales. |
| PATCH | /api/usuarios/{id}/password | Propio o ADMIN | Cambiar contraseña. |
| DELETE | /api/usuarios/{id} | Propio o ADMIN | Eliminar usuario. |

### Citas (/api/citas) — autenticado
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| POST | /api/citas | Agendar cita para el usuario autenticado. |
| GET | /api/citas | Paginar citas del usuario (filtros estado, fecha, desde, hasta, turno). |
| GET | /api/citas/disponibilidad | Consultar disponibilidad (filtros doctorId, especialidadId, fecha, desde, hasta, limiteOpciones). |
| PATCH | /api/citas/{id}/reprogramar | Reprogramar cita (propia). |
| PATCH | /api/citas/{id}/cancelar | Cancelar cita (propia; idempotente). |

### Admin Citas (/api/admin/citas) — ADMIN
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| GET | /api/admin/citas | Paginar todas las citas (filtros estado, fecha, desde, hasta, turno). |
| PATCH | /api/admin/citas/{id}/completar | Marcar cita como COMPLETADA. |

### Público (/api/publico) — sin autenticación
| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| GET | /api/publico/doctores | Paginar doctores activos con especialidades (filtro especialidadId). |
| GET | /api/publico/doctores/{id} | Detalle de doctor activo. |
| GET | /api/publico/doctores/{id}/horarios | Horarios de doctor activo. |

---

## Ejemplos de request/response

Crear cita (maria@example.com, doctor 1, 2027-01-04 09:00):
```bash
http --auth maria@example.com:maria123 POST http://localhost:8080/api/citas \
  doctorId:=1 \
  especialidadId:=2 \
  fechaHora="2027-01-04T09:00:00" \
  motivo="Revisión nutricional"
```

Respuesta 201 Created:
```json
{
  "id": 10,
  "usuarioId": 3,
  "usuarioNombre": "María López",
  "doctorId": 1,
  "doctorNombre": "Valentina Ríos",
  "especialidadId": 2,
  "especialidadNombre": "Nutrición",
  "fechaHora": "2027-01-04T09:00:00",
  "motivo": "Revisión nutricional",
  "estado": "PROGRAMADA"
}
```

Consultar disponibilidad:
```bash
http --auth maria@example.com:maria123 GET "http://localhost:8080/api/citas/disponibilidad?doctorId=1&limiteOpciones=3"
```

Cancelar cita:
```bash
http --auth maria@example.com:maria123 PATCH http://localhost:8080/api/citas/10/cancelar
```

Error (RFC 9457) — doctor inexistente:
```json
{
  "type": "https://consultorio.krisbelgv.dev/errores/doctor-no-encontrado",
  "title": "Doctor no encontrado",
  "status": 404,
  "detail": "No se encontró un doctor con el ID: 999",
  "instance": "/api/citas",
  "doctorId": 999
}
```

---

## Reglas de negocio

- Horario del consultorio (configurable): apertura 07:00, cierre 15:00, días permitidos lunes a sábado, duración mínima de consulta 15m. Se definen en application.properties vía ConsultorioProperties.
- Cruce de horarios: un mismo doctor no puede tener dos horarios que se superpongan en el mismo día. Se valida en HorarioService.
- Agendamiento: solo se agenda si el doctor está activo, atiende en ese horario y no existe otra cita PROGRAMADA en ese fechaHora.
- Un doctor a la vez: el consultorio está pensado para un paciente y un doctor atendiendo simultáneamente. Los doctores cubren horarios en relevo: a una hora determinada, solo un doctor tiene horario en el consultorio. Por eso, al crear un horario se valida que no se superponga con el de otro doctor, y al agendar una cita se valida que no exista otra cita PROGRAMADA en ese fechaHora (sin filtrar por doctorId). Si el consultorio creciera y admitiera varios doctores simultáneos, ambas validaciones deberían filtrar por doctorId.
- Cancelación idempotente: cancelar una cita ya cancelada devuelve 200 sin cambios.
- Reprogramación: no se puede reprogramar una cita cancelada (409). Si la nueva fecha es igual a la actual, retorna la cita sin cambios. Se valida disponibilidad del doctor y que no haya otra cita PROGRAMADA en el nuevo horario.
- Propiedad de recursos: un usuario USER solo puede ver/modificar sus propios datos y citas (@PreAuthorize("#id == authentication.principal.id or hasRole('ADMIN')")). Un ADMIN puede acceder a todos.
- Registro público: POST /api/usuarios es público y siempre crea ROLE_USER. El ROLE_ADMIN se siembra en data.sql.

---

## Testing

```bash
mvn test
```

Tests de integración por controlador (EspecialidadControllerTest, DoctorControllerTest, HorarioControllerTest, PublicControllerTest, UsuarioControllerTest, CitaControllerTest, AdminCitaControllerTest) con @SpringBootTest, MockMvc, @ActiveProfiles("test") (H2 en memoria) y @Transactional (rollback entre tests). El test de arquitectura ModularityTest ejecuta ApplicationModules.of(ConsultorioApplication.class).verify() para comprobar los límites entre módulos. Los tests cubren happy paths, validaciones (400), seguridad (401/403), recursos inexistentes (404), conflictos (409) y reglas de negocio (422).

---

## Monitoreo

Actuator expone health, info, metrics. /actuator/health es público; /actuator/** requiere ADMIN. Métricas personalizadas: citas.creadas y citas.canceladas (contadores Micrometer), incrementadas en CitaService. Consulta: GET /actuator/metrics/citas.creadas con auth ADMIN.

---

## Correspondencia con el proyecto original

El proyecto original sugería una API de adopción de mascotas. Esta implementación adapta el mismo dominio a un consultorio médico (Mascota → Doctor/Cita, Tipo de mascota → Especialidad, Adopción → Cita, Disponible → activo/EstadoCita), manteniendo los requisitos y añadiendo extras como validación de inputs, CRUD de Usuario, eventos de dominio y test de arquitectura Modulith. El detalle completo de la correspondencia está en la [documentación PDF](Documentación.pdf).

---

## Limitaciones y mejoras futuras

- HATEOAS no implementado.
- Base de datos H2 (no PostgreSQL/Supabase).
- Notificaciones por correo simuladas (log), no reales.
- Sin paginación por cursor (se usa page/size).
- Roles limitados a ADMIN y USER.
- Sin auditoría de cambios.

---

## Autoría

KrisbelGV. Proyecto final del bootcamp de Backend con Java y Spring, Código Facilito (G2).

- GitHub: https://github.com/KrisbelGV
- Bootcamp: https://codigofacilito.com/programas/backend-java-spring-g2
- Notas: https://github.com/KrisbelGV/notas-java-spring-codigo-facilito

---

## Licencia

Este proyeto está bajo la [Licencia MIT](./LICENSE)