# Decisions — Registro de Decisiones Técnicas

## 1. Spring WebFlux vs Spring MVC

**Decisión:** Spring WebFlux (reactivo).

**Justificación:** En un contexto bancario de alta concurrencia, el modelo no-bloqueante
de WebFlux mejora el throughput ya que las operaciones de I/O (BD, llamadas externas)
no bloquean threads del servidor. Validado con Spring Boot 3 + R2DBC.

**Corrección de IA:** El borrador generado inicialmente usaba Spring MVC con `@PostMapping`
retornando tipos síncronos. Se corrigió para usar `Mono<ResponseEntity<>>` en todos los endpoints.

---

## 2. Contract-First con openapi-generator

**Decisión:** El contrato `openapi/payment-initiation.yaml` es fuente de verdad.
El plugin `openapi-generator-maven-plugin` genera interfaces (`interfaceOnly: true`)
y DTOs que el `PaymentOrderController` implementa.

**Justificación:** Garantiza que el contrato publicado (YAML) y la implementación
no puedan desincronizarse. Cualquier cambio en el YAML falla el build si el controller
no implementa la nueva firma.

**Corrección de IA:** El generador propuso `skipDefaultInterface: false` (con delegate pattern).
Se cambió a `skipDefaultInterface: true` para una implementación más directa y testeable.
También se desactivó `openApiNullable` para evitar la dependencia en `JsonNullable` en los modelos.

---

## 3. Arquitectura Hexagonal

**Decisión:** Estructura de paquetes:
- `domain/` — modelo puro sin dependencias de framework
- `application/` — servicios y comandos de aplicación
- `adapter/web/` — controladores y mappers HTTP
- `adapter/persistence/` — repositorios R2DBC y mappers de persistencia
- `adapter/exception/` — manejo global de errores

**Justificación:** El dominio no importa ninguna clase de Spring o de la capa de
infraestructura. Los adaptadores dependen del dominio, nunca al revés. Esto facilita
cambiar tecnologías (e.g., reemplazar R2DBC por otro ORM) sin tocar el dominio.

---

## 4. R2DBC con H2 para local/tests, PostgreSQL para producción

**Decisión:** H2 in-memory via `r2dbc-h2` para desarrollo local y pruebas.
PostgreSQL via `r2dbc-postgresql` para producción (docker-compose).

**Justificación:** Permite ejecutar `mvn test` sin infraestructura externa.
El schema.sql es portable (sintaxis compatible con ambos).

**Flyway descartado:** Flyway no soporta R2DBC directamente (requiere JDBC).
Se usa `spring.sql.init.mode=always` con `schema.sql` para inicialización.

---

## 5. Mapeo LocalDateTime ↔ OffsetDateTime

**Decisión:** La entidad de persistencia usa `LocalDateTime` (compatible con TIMESTAMP
en H2 y PostgreSQL via R2DBC). El dominio usa `OffsetDateTime` (timezone-aware).
El mapper de persistencia convierte asumiendo UTC.

**Justificación:** El driver R2DBC de H2 no soporta `OffsetDateTime` directamente
en columnas TIMESTAMP. Almacenar en UTC y reconvertir en el mapper es un patrón
seguro y portable.

---

## 6. RFC 7807 — Problem Details

**Decisión:** Todos los errores HTTP retornan `application/problem+json` con el
schema `ProblemDetail` de Spring 6 (nativo en Spring Boot 3).

**Justificación:** Estándar de la industria para APIs REST. Los consumidores pueden
parsear errores de forma predecible. El `GlobalExceptionHandler` centraliza el manejo.

---

## 7. Estrategia de Tests

| Tipo | Tecnología | Alcance |
|------|-----------|---------|
| Unit - Dominio | JUnit 5 + AssertJ | Money, PaymentOrder |
| Unit - Servicio | JUnit 5 + Mockito + StepVerifier | PaymentOrderService |
| Unit - Mapper | JUnit 5 + AssertJ + Mappers.getMapper() | Web y Persistence mappers |
| Slice - Web | @WebFluxTest + WebTestClient + @MockitoBean | Controller + exception handler |
| Integration E2E | @SpringBootTest + H2 + WebTestClient | Stack completo |

**Ajuste de IA:** Copilot generó `@MockBean` (deprecated), corregido a `@MockitoBean` de Spring Boot 3.4+.
